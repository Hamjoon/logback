package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code accept(ClientVisitor<T>)} method of {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunner_accept_4_SBTest {

    /**
     * A minimal concrete implementation of {@link ConcurrentServerRunner} that
     * allows us to inject a controllable client collection and to observe calls
     * to {@code addError}.
     */
    private static class TestRunner extends ConcurrentServerRunner<String> {
        private final List<String> clients = new ArrayList<>();

        void addClient(String client) {
            clients.add(client);
        }

        @Override
        protected Collection<String> copyClients() {
            // Return a shallow copy to mimic the real implementation.
            return new ArrayList<>(clients);
        }

        // Expose the protected addError method for verification.
        @Override
        public void addError(String msg) {
            super.addError(msg);
        }
    }

    @Test
    public void testAccept() {
        // Arrange ------------------------------------------------------------
        TestRunner realRunner = new TestRunner();
        realRunner.addClient("first");
        realRunner.addClient("second");

        // Create a spy so we can verify that addError is invoked.
        TestRunner runner = Mockito.spy(realRunner);

        // Mock a ClientVisitor.
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<String> visitor =
                (ConcurrentServerRunner.ClientVisitor<String>) mock(ConcurrentServerRunner.ClientVisitor.class);

        // visitor.visit("first") does nothing, visitor.visit("second") throws.
        doNothing().when(visitor).visit("first");
        doThrow(new RuntimeException("boom")).when(visitor).visit("second");

        // Act ----------------------------------------------------------------
        runner.accept(visitor);

        // Assert -------------------------------------------------------------
        // Both clients must have been visited.
        verify(visitor, times(1)).visit("first");
        verify(visitor, times(1)).visit("second");

        // The exception from the second client must have been turned into an error.
        verify(runner, times(1)).addError(Mockito.contains("second"));
        verify(runner, times(1)).addError(Mockito.contains("boom"));
    }
}
