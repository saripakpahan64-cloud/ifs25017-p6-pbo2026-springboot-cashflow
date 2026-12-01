package org.delcom.ifs25017springbootcashflow.adapter.ai;

import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25017springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25017springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25017springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25017springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OpenAiFinanceServiceTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private HttpServer server;
    private String serverUrl;
    private String mockResponseBody;
    private int mockResponseCode;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/chat/completions", exchange -> {
            byte[] bytes = mockResponseBody != null ? mockResponseBody.getBytes(StandardCharsets.UTF_8) : new byte[0];
            exchange.sendResponseHeaders(mockResponseCode, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
        serverUrl = "http://localhost:" + server.getAddress().getPort();
        mockResponseCode = 200;
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    /** Membungkus teks konten AI menjadi respon OpenAI-compatible yang valid. */
    private static String respond(String content) {
        return MAPPER.writeValueAsString(
                Map.of("choices", List.of(Map.of("message", Map.of("content", content)))));
    }

    private OpenAiFinanceService service() {
        return new OpenAiFinanceService(serverUrl, "valid-key", "test-model");
    }

    @Test
    void generatesTransactionsSuccessfully() throws Exception {
        mockResponseBody = respond("[{\"description\":\"Gaji bulanan\",\"amount\":5000000,\"type\":\"INCOME\"},"
                + "{\"description\":\"Makan siang\",\"amount\":25000,\"type\":\"EXPENSE\"}]");

        List<AiGeneratedTransaction> items = service().generateTransactions("Gaji 5 juta, makan 25 ribu");
        assertEquals(2, items.size());
        assertEquals("Gaji bulanan", items.get(0).description());
        assertEquals(5_000_000, items.get(0).amount());
        assertEquals(TransactionType.INCOME, items.get(0).type());
        assertEquals(TransactionType.EXPENSE, items.get(1).type());
    }

    @Test
    void acceptsIndonesianTypeStringAndDecimalAmounts() throws Exception {
        mockResponseBody = respond("[{\"description\":\"Bonus\",\"amount\":\"1,500.4\",\"type\":\"Pemasukan\"},"
                + "{\"description\":\"Parkir\",\"amount\":2000.0,\"type\":\"pengeluaran\"}]");

        List<AiGeneratedTransaction> items = service().generateTransactions("Catatan");
        assertEquals(2, items.size());
        assertEquals(1500, items.get(0).amount());
        assertEquals(TransactionType.INCOME, items.get(0).type());
        assertEquals(2000, items.get(1).amount());
        assertEquals(TransactionType.EXPENSE, items.get(1).type());
    }

    @Test
    void skipsInvalidItems() throws Exception {
        mockResponseBody = respond("[{},"
                + "{\"description\":\"   \",\"amount\":100,\"type\":\"INCOME\"},"
                + "{\"description\":\"Tanpa jumlah\",\"type\":\"INCOME\"},"
                + "{\"description\":\"Tanpa tipe\",\"amount\":100},"
                + "{\"description\":\"Jumlah nol\",\"amount\":0,\"type\":\"INCOME\"},"
                + "{\"description\":\"Jumlah teks\",\"amount\":\"abc\",\"type\":\"INCOME\"},"
                + "{\"description\":\"Tipe asing\",\"amount\":100,\"type\":\"lainnya\"},"
                + "{\"description\":\"Valid\",\"amount\":100,\"type\":\"EXPENSE\"}]");

        List<AiGeneratedTransaction> items = service().generateTransactions("Catatan");
        assertEquals(1, items.size());
        assertEquals("Valid", items.get(0).description());
    }

    @Test
    void handlesMarkdownCodeFencesAndFallbackModel() throws Exception {
        mockResponseBody = respond("```json\n[{\"description\":\"Tugas 1\",\"amount\":100,\"type\":\"INCOME\"}]\n```");

        OpenAiFinanceService service = new OpenAiFinanceService(serverUrl + "/", "valid-key", "   ");
        List<AiGeneratedTransaction> items = service.generateTransactions("Catatan");
        assertEquals(1, items.size());
        assertEquals("Tugas 1", items.get(0).description());
    }

    @Test
    void handlesCodeFenceWithoutNewlineAndWithoutClosingFence() throws Exception {
        mockResponseBody = respond("```[{\"description\":\"Inline\",\"amount\":100,\"type\":\"INCOME\"}]");

        List<AiGeneratedTransaction> items = service().generateTransactions("Catatan");
        assertEquals(1, items.size());
        assertEquals("Inline", items.get(0).description());
    }

    @Test
    void handlesCodeFenceWithoutNewlineWithClosingFence() throws Exception {
        mockResponseBody = respond("```[{\"description\":\"Inline 2\",\"amount\":100,\"type\":\"EXPENSE\"}]```");

        List<AiGeneratedTransaction> items = service().generateTransactions("Catatan");
        assertEquals(1, items.size());
        assertEquals("Inline 2", items.get(0).description());
    }

    @Test
    void handlesEndpointAlreadyEndingWithChatCompletions() throws Exception {
        mockResponseBody = respond("[{\"description\":\"Satu\",\"amount\":100,\"type\":\"INCOME\"}]");

        OpenAiFinanceService service = new OpenAiFinanceService(serverUrl + "/chat/completions", "valid-key", null);
        assertEquals(1, service.generateTransactions("Catatan").size());
    }

    @Test
    void rejectsInvalidInputs() {
        OpenAiFinanceService service = new OpenAiFinanceService("http://localhost", "valid-key", "model");
        assertThrows(ValidationException.class, () -> service.generateTransactions(null));
        assertThrows(ValidationException.class, () -> service.generateTransactions("   "));

        OpenAiFinanceService nullEndpoint = new OpenAiFinanceService(null, "valid-key", "model");
        assertThrows(ValidationException.class, () -> nullEndpoint.generateTransactions("Prompt"));

        OpenAiFinanceService blankEndpoint = new OpenAiFinanceService("   ", "valid-key", "model");
        assertThrows(ValidationException.class, () -> blankEndpoint.generateTransactions("Prompt"));

        OpenAiFinanceService nullKey = new OpenAiFinanceService("http://localhost", null, "model");
        assertThrows(ValidationException.class, () -> nullKey.generateTransactions("Prompt"));

        OpenAiFinanceService blankKey = new OpenAiFinanceService("http://localhost", "   ", "model");
        assertThrows(ValidationException.class, () -> blankKey.generateTransactions("Prompt"));
    }

    @Test
    void throwsOnHttpError() {
        mockResponseCode = 500;
        mockResponseBody = "Internal Server Error";

        DomainException ex = assertThrows(DomainException.class, () -> service().generateTransactions("Catatan"));
        assertNotNull(ex.getMessage());
    }

    @Test
    void throwsOnMissingChoicesOrEmptyContent() {
        OpenAiFinanceService service = service();

        mockResponseBody = "{}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Catatan"));

        mockResponseBody = "{\"choices\": []}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Catatan"));

        mockResponseBody = "{\"choices\": [{}]}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Catatan"));

        mockResponseBody = "{\"choices\": [{\"message\": {}}]}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Catatan"));
    }

    @Test
    void throwsWhenContentIsNotJsonArrayOrEmptyResults() {
        OpenAiFinanceService service = service();

        mockResponseBody = respond("{\"single\": 1}");
        assertThrows(DomainException.class, () -> service.generateTransactions("Catatan"));

        mockResponseBody = respond("[{\"description\":\"\",\"amount\":100,\"type\":\"INCOME\"}]");
        assertThrows(DomainException.class, () -> service.generateTransactions("Catatan"));

        mockResponseBody = respond("invalid json syntax");
        assertThrows(DomainException.class, () -> service.generateTransactions("Catatan"));
    }

    @Test
    void handlesHttpClientExceptions() throws Exception {
        HttpClient mockClient = mock(HttpClient.class);
        when(mockClient.send(any(HttpRequest.class), any()))
                .thenThrow(new IOException("Connection refused"));

        OpenAiFinanceService service =
                new OpenAiFinanceService("http://localhost:1234", "key", "model", mockClient, new ObjectMapper());
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));

        when(mockClient.send(any(HttpRequest.class), any()))
                .thenThrow(new InterruptedException("Interrupted"));
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));
    }

    @Test
    void handlesSerializationError() {
        ObjectMapper mockMapper = mock(ObjectMapper.class);
        when(mockMapper.writeValueAsString(any())).thenThrow(new RuntimeException("Serialization failure"));

        OpenAiFinanceService service =
                new OpenAiFinanceService("http://localhost:1234", "key", "model", HttpClient.newHttpClient(), mockMapper);
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));
    }
}
