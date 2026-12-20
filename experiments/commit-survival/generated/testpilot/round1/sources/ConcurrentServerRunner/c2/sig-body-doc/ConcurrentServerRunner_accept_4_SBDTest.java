package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArraySet;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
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
    public void testAccept() {
        // ----- arrange -------------------------------------------------------
        // concrete runner for String clients
        class StringRunner extends ConcurrentServerRunner<String> {
            // expose the client set for the test
            void addClient(String client) {
                this.clients.add(client);
            }

            @Override
            public void run() {
                // no‑op – not needed for this test
            }
        }

        StringRunner realRunner = new StringRunner();
        realRunner.addClient("c1");
        realRunner.addClient("c2");

        // spy the runner so we can verify protected addError calls
        ConcurrentServerRunner<String> runner = spy(realRunner);

        // mock visitor
        @SuppressWarnings("unchecked")
        ClientVisitor<String> visitor = mock(ClientVisitor.class);
        // normal execution for first client
        doNothing().when(visitor).visit("c1");
        // second client throws a RuntimeException
        doThrow(new RuntimeException("boom")).when(visitor).visit("c2");

        // ----- act -----------------------------------------------------------
        runner.accept(visitor);

        // ----- assert ---------------------------------------------------------
        // visitor must have been called for both clients (order not guaranteed)
        verify(visitor, times(1)).visit("c1");
        verify(visitor, times(1)).visit("c2");

        // verify that addError was called exactly once with a message containing
        // the failing client identifier and the exception message
        verify(runner, times(1)).addError(argThat(containsString("c2: java.lang.RuntimeException: boom")));

        // no other error recordings
        verifyNoMoreInteractions(runner);
    }
}
