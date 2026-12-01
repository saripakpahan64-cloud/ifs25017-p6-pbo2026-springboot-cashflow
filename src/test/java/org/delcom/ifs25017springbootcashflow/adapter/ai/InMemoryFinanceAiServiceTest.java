package org.delcom.ifs25017springbootcashflow.adapter.ai;

import org.delcom.ifs25017springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25017springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25017springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25017springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InMemoryFinanceAiServiceTest {

    @Test
    void generatesDefaultTransactions() throws Exception {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService();
        List<AiGeneratedTransaction> items = service.generateTransactions("Bulan ini");
        assertEquals(2, items.size());
        assertEquals(TransactionType.INCOME, items.get(0).type());
        assertEquals(TransactionType.EXPENSE, items.get(1).type());
    }

    @Test
    void usesCannedResponsesWhenProvided() throws Exception {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService(List.of(
                new AiGeneratedTransaction("Custom 1", 100, TransactionType.INCOME)
        ));
        service.addCannedResponse("Custom 2", 200, TransactionType.EXPENSE);

        List<AiGeneratedTransaction> items = service.generateTransactions("Any prompt");
        assertEquals(2, items.size());
        assertEquals("Custom 1", items.get(0).description());
        assertEquals("Custom 2", items.get(1).description());
    }

    @Test
    void handlesNullCannedListConstructor() throws Exception {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService(null);
        assertEquals(2, service.generateTransactions("Test").size());
    }

    @Test
    void rejectsBlankPrompt() {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService();
        assertThrows(ValidationException.class, () -> service.generateTransactions(null));
        assertThrows(ValidationException.class, () -> service.generateTransactions("   "));
    }

    @Test
    void simulatesFailure() {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService();
        service.setSimulateFailure(true);
        assertThrows(DomainException.class, () -> service.generateTransactions("Test"));
    }
}
