package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;
import java.util.concurrent.CopyOnWriteArraySet;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ConcurrentServerRunner#accept(ClientVisitor)}.
 */
public class ConcurrentServerRunner_accept_4_SBDTest {

    /**
     * Verifies that {@code accept} iterates over a snapshot of the current clients,
     * invokes the visitor for each client, and records an error when the visitor
     * throws a {@link RuntimeException}.
     */
    @Test
    public void testAccept() throws Exception {
        // ----- arrange -------------------------------------------------------
        // concrete runner for generic {@link Client} objects
        class TestRunner extends ConcurrentServerRunner<Client> {
            @Override
            protected void configureClient(Client client) {
                // no‑op – not needed for this test
            }

            @Override
            public void run() {
                // no‑op – not needed for this test
            }
        }

        // create a spy so we can verify protected addError calls
        TestRunner realRunner = new TestRunner();
        TestRunner runner = spy(realRunner);

        // create two mock clients; their toString() will be used as identifier
        Client c1 = mock(Client.class);
        when(c1.toString()).thenReturn("c1");
        Client c2 = mock(Client.class);
        when(c2.toString()).thenReturn("c2");

        // inject the mock clients into the private 'clients' set via reflection
        Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CopyOnWriteArraySet<Client> clients = (CopyOnWriteArraySet<Client>) clientsField.get(runner);
        clients.add(c1);
        clients.add(c2);

        // mock visitor
        @SuppressWarnings("unchecked")
        ClientVisitor<Client> visitor = mock(ClientVisitor.class);
        // normal execution for first client
        doNothing().when(visitor).visit(c1);
        // second client throws a RuntimeException
        doThrow(new RuntimeException("boom")).when(visitor).visit(c2);

        // ----- act -----------------------------------------------------------
        runner.accept(visitor);

        // ----- assert ---------------------------------------------------------
        // visitor must have been called for both clients (order not guaranteed)
        verify(visitor, times(1)).visit(c1);
        verify(visitor, times(1)).visit(c2);

        // verify that addError was called exactly once with a message containing
        // the failing client identifier and the exception message
        verify(runner, times(1)).addError(argThat(contains("c2: java.lang.RuntimeException: boom")));

        // no other interactions with the runner
        verifyNoMoreInteractions(runner);
    }
}
