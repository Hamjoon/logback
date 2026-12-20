package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code accept(ClientVisitor<T>)} method of {@link ConcurrentServerRunner}.
 * The test verifies that:
 * <ul>
 *   <li>each client returned by {@code copyClients()} is visited</li>
 *   <li>a {@link RuntimeException} thrown by the visitor is caught and reported via {@code addError}</li>
 * </ul>
 */
public class ConcurrentServerRunner_accept_4_SBTest {

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner} that
     * allows us to control the client collection and capture error messages.
     */
    private static class TestRunner extends ConcurrentServerRunner<String> {

        private final List<String> clients = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        /** Adds a client that will be returned by {@code copyClients()}. */
        void addClient(String client) {
            clients.add(client);
        }

        /** Returns the errors recorded via {@code addError}. */
        List<String> getErrors() {
            return errors;
        }

        /** {@inheritDoc} */
        @Override
        protected Collection<String> copyClients() {
            // Return a shallow copy to mimic the real implementation.
            return new ArrayList<>(clients);
        }

        /** {@inheritDoc} */
        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        // The abstract class may declare other abstract lifecycle methods.
        // For the purpose of this test they can be no‑ops.
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }
    }

    @Test
    public void testAccept() {
        // Arrange: create a runner with two clients.
        TestRunner runner = new TestRunner();
        runner.addClient("client1");
        runner.addClient("client2");

        // Create a mock visitor.
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<String> visitor =
                (ConcurrentServerRunner.ClientVisitor<String>) Mockito.mock(ConcurrentServerRunner.ClientVisitor.class);

        // visitor.visit("client1") succeeds, visitor.visit("client2") throws.
        Mockito.doNothing().when(visitor).visit("client1");
        Mockito.doThrow(new RuntimeException("boom")).when(visitor).visit("client2");

        // Act: invoke the method under test.
        runner.accept(visitor);

        // Assert: both clients were visited.
        Mockito.verify(visitor).visit("client1");
        Mockito.verify(visitor).visit("client2");

        // Assert: the RuntimeException was caught and an error was recorded.
        List<String> errors = runner.getErrors();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        String errorMsg = errors.get(0);
        assertThat(errorMsg, Matchers.containsString("client2"));
        assertThat(errorMsg, Matchers.containsString("boom"));
    }
}
