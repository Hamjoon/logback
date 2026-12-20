package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_accept_4_SBTest {

    @Test
    public void testAccept() {
        // Create a spy of an anonymous concrete ConcurrentServerRunner<String>
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner<String> runner = (ConcurrentServerRunner<String>) Mockito.spy(
                new ConcurrentServerRunner<String>() {
                    // expose copyClients for the spy – the real implementation is irrelevant
                    @Override
                    protected Collection<String> copyClients() {
                        return super.copyClients();
                    }
                });

        // Prepare a deterministic client collection
        Collection<String> clients = Arrays.asList("client1", "client2");
        // Stub copyClients() to return our collection
        doReturn(clients).when(runner).copyClients();

        // Mock a ClientVisitor
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<String> visitor = mock(ConcurrentServerRunner.ClientVisitor.class);

        // visitor.visit("client1") succeeds, visitor.visit("client2") throws RuntimeException
        doNothing().when(visitor).visit("client1");
        doThrow(new RuntimeException("boom")).when(visitor).visit("client2");

        // Execute the method under test
        runner.accept(visitor);

        // Verify that visit was invoked for both clients
        verify(visitor, times(1)).visit("client1");
        verify(visitor, times(1)).visit("client2");

        // Verify that the error handling path was triggered for the exception‑throwing client
        // addError is defined in ContextAwareBase (a superclass of ConcurrentServerRunner)
        verify(runner, times(1)).addError(Mockito.matches("client2: .*boom.*"));
    }
}
