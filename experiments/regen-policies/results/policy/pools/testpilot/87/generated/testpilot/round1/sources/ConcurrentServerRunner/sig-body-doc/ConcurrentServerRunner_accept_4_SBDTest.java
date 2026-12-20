package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;

/**
 * Tests the {@link ConcurrentServerRunner#accept(ClientVisitor)} method.
 */
public class ConcurrentServerRunner_accept_4_SBDTest {

    /**
     * A minimal concrete implementation of {@link ConcurrentServerRunner} that
     * stores clients in a list and records error messages for verification.
     */
    private static class TestRunner extends ConcurrentServerRunner<String> {

        private final List<String> clientList = new ArrayList<>();
        private final List<String> errorMessages = new ArrayList<>();

        /** Adds a client to the internal list (mirrors the real add method). */
        @Override
        public void add(String client) {
            clientList.add(client);
        }

        /** Returns a copy of the internal client collection. */
        @Override
        protected Collection<String> copyClients() {
            return new ArrayList<>(clientList);
        }

        /** Captures error messages instead of delegating to the real logging infrastructure. */
        @Override
        protected void addError(String msg) {
            errorMessages.add(msg);
        }

        /** No‑op run implementation – not needed for this test. */
        @Override
        public void run() {
            // intentionally empty
        }

        /** Exposes the recorded error messages for assertions. */
        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    @Test
    public void testAccept() {
        // Arrange: create runner and populate it with two clients
        TestRunner runner = new TestRunner();
        runner.add("good");
        runner.add("bad");

        // Create a mock visitor; make it throw on the "bad" client
        @SuppressWarnings("unchecked")
        ClientVisitor<String> visitor = Mockito.mock(ClientVisitor.class);
        Mockito.doThrow(new RuntimeException("boom")).when(visitor).visit("bad");

        // Act: invoke the method under test
        runner.accept(visitor);

        // Assert: visitor.visit should have been called for both clients
        Mockito.verify(visitor, times(1)).visit("good");
        Mockito.verify(visitor, times(1)).visit("bad");

        // The error message generated for the exception should be recorded
        List<String> errors = runner.getErrorMessages();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        assertThat(errors, contains("bad: java.lang.RuntimeException: boom"));
    }
}
