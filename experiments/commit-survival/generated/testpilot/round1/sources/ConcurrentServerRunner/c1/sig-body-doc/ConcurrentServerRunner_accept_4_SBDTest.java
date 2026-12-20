package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests the {@code accept(ClientVisitor<T>)} method of {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunner_accept_4_SBDTest {

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner} that stores
     * clients in a list and provides a copy of that list to {@code accept}.
     */
    static class SimpleRunner extends ConcurrentServerRunner<String> {
        private final List<String> clientList = new ArrayList<>();

        void addClient(String client) {
            clientList.add(client);
        }

        @Override
        protected Collection<String> copyClients() {
            // Return a snapshot so that modifications during iteration do not affect the loop.
            return new ArrayList<>(clientList);
        }

        @Override
        public void run() {
            // No‑op – not needed for this test.
        }
    }

    @Test
    public void testAccept() {
        // Arrange: create a runner with two clients.
        SimpleRunner runner = Mockito.spy(new SimpleRunner());
        runner.addClient("c1");
        runner.addClient("c2");

        // Mock a ClientVisitor that throws on the second client.
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<String> visitor =
                Mockito.mock(ConcurrentServerRunner.ClientVisitor.class);
        Mockito.doThrow(new RuntimeException("boom"))
               .when(visitor).visit("c2");

        // Act: invoke the method under test.
        runner.accept(visitor);

        // Assert: the visitor was asked to visit both clients.
        Mockito.verify(visitor).visit("c1");
        Mockito.verify(visitor).visit("c2");

        // Assert: a single error was recorded for the exception‑throwing client.
        Mockito.verify(runner).addError("c2: java.lang.RuntimeException: boom");
    }
}
