package org.delcom.ifs25017springbootcashflow.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25017springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25017springbootcashflow.framework.auth.AuthSession;

@Route(value = "")
public class RootView extends Div implements BeforeEnterObserver {

    private final IUserRepository userRepository;

    public RootView(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(userRepository).isPresent()) {
            event.forwardTo(FinanceView.class);
        } else {
            event.forwardTo(LoginView.class);
        }
    }
}
