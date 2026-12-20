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
     * Minimal concrete implementation of {@link ConcurrentServerRunner} that
     * allows us to inject a controllable client collection and to observe calls
     * to {@code addError}.
     */
    private static class TestRunner extends ConcurrentServerRunner<ConcurrentServerRunner.Client> {

        private final List<ConcurrentServerRunner.Client> clients = new ArrayList<>();

        void addClient(ConcurrentServerRunner.Client client) {
            clients.add(client);
        }

        @Override
        protected Collection<ConcurrentServerRunner.Client> copyClients() {
            // Return a shallow copy to mimic the real implementation.
            return new ArrayList<>(clients);
        }

        @Override
        protected void configureClient(ConcurrentServerRunner.Client client) {
            // No special configuration needed for the test.
        }

        // Expose the protected addError method for verification.
        @Override
        public void addError(String msg) {
            super.addError(msg);
        }
    }

    @Test
    public void testAccept() {
        // ------------------------------------------------------------ Arrange
        TestRunner realRunner = new TestRunner();

        // create two mock clients – they will be distinguished by their toString()
        ConcurrentServerRunner.Client client1 = mock(ConcurrentServerRunner.Client.class);
        when(client1.toString()).thenReturn("first");
        ConcurrentServerRunner.Client client2 = mock(ConcurrentServerRunner.Client.class);
        when(client2.toString()).thenReturn("second");

        realRunner.addClient(client1);
        realRunner.addClient(client2);

        // Spy the runner so we can verify that addError is invoked.
        TestRunner runner = Mockito.spy(realRunner);

        // Mock a ClientVisitor.
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<ConcurrentServerRunner.Client> visitor =
                (ConcurrentServerRunner.ClientVisitor<ConcurrentServerRunner.Client>) mock(ConcurrentServerRunner.ClientVisitor.class);

        // visitor.visit(first) does nothing, visitor.visit(second) throws.
        doNothing().when(visitor).visit(client1);
        doThrow(new RuntimeException("boom")).when(visitor).visit(client2);

        // --------------------------------------------------------------- Act
        runner.accept(visitor);

        // ------------------------------------------------------------ Assert
        // Both clients must have been visited.
        verify(visitor, times(1)).visit(client1);
        verify(visitor, times(1)).visit(client2);

        // The exception from the second client must have been turned into an error.
        verify(runner, times(1)).addError(Mockito.contains("second"));
        verify(runner, times(1)).addError(Mockito.contains("boom"));
    }
}
