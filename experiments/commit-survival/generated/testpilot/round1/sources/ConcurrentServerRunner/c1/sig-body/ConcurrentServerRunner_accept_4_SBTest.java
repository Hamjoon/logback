package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_accept_4_SBTest {

    /**
     * A concrete runner that lets the test control the client collection and capture error messages.
     */
    private static class TestRunner extends ConcurrentServerRunner<String> {
        final List<String> clientList = new ArrayList<>();
        final List<String> errorMessages = new ArrayList<>();

        @Override
        protected Collection<String> copyClients() {
            // Return a copy to mimic the real implementation.
            return new ArrayList<>(clientList);
        }

        @Override
        public void addError(String msg) {
            // Capture the error instead of delegating to the real ContextAwareBase.
            errorMessages.add(msg);
        }
    }

    @Test
    public void testAccept() {
        // Arrange: create a runner with two clients.
        TestRunner runner = new TestRunner();
        runner.clientList.add("client1");
        runner.clientList.add("client2");

        // Mock a ClientVisitor that succeeds for the first client and throws for the second.
        @SuppressWarnings("unchecked")
        ClientVisitor<String> visitor = (ClientVisitor<String>) mock(ClientVisitor.class);
        doNothing().when(visitor).visit("client1");
        doThrow(new RuntimeException("boom")).when(visitor).visit("client2");

        // Act: invoke the method under test.
        runner.accept(visitor);

        // Assert: visitor.visit should have been called for both clients.
        verify(visitor, times(1)).visit("client1");
        verify(visitor, times(1)).visit("client2");

        // The exception from the second client must have been turned into an error message.
        assertEquals("Exactly one error should have been recorded", 1, runner.errorMessages.size());
        String error = runner.errorMessages.get(0);
        // The message format is "<client>: <exception>"
        assertThat(error, containsString("client2: java.lang.RuntimeException: boom"));
    }
}
