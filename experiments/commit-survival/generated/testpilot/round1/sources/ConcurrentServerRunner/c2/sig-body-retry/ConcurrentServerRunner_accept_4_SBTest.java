package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_accept_4_SBTest {

    /**
     * Minimal {@link ConcurrentServerRunner.Client} implementation used for the test.
     */
    private static class DummyClient implements ConcurrentServerRunner.Client {
        private final String name;

        DummyClient(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Concrete subclass of {@link ConcurrentServerRunner} that satisfies the abstract
     * contract.  The {@code configureClient} method is a no‑op because the test does
     * not depend on any configuration logic.
     */
    private static class TestRunner extends ConcurrentServerRunner<DummyClient> {

        TestRunner(ServerListener<DummyClient> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected void configureClient(DummyClient client) {
            // no configuration needed for the test
        }
    }

    @Test
    public void testAccept() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build a runner instance (real object, not a spy – we will spy later)
        // --------------------------------------------------------------------
        ServerListener<DummyClient> dummyListener = mock(ServerListener.class);
        Executor dummyExecutor = Executors.newSingleThreadExecutor();

        TestRunner realRunner = new TestRunner(dummyListener, dummyExecutor);

        // --------------------------------------------------------------------
        // 2. Populate the runner's internal client collection.
        //    The collection is private, so we reach in via reflection.
        // --------------------------------------------------------------------
        // The field name used by the reference implementation is "clients".
        // If the implementation changes, adjust the name accordingly.
        java.lang.reflect.Field clientsField = ConcurrentServerRunner.class
                .getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<DummyClient> clientSet = (Set<DummyClient>) clientsField.get(realRunner);
        clientSet.addAll(Arrays.asList(
                new DummyClient("client1"),
                new DummyClient("client2")
        ));

        // --------------------------------------------------------------------
        // 3. Spy the runner so we can verify the protected addError call.
        // --------------------------------------------------------------------
        TestRunner runner = Mockito.spy(realRunner);

        // --------------------------------------------------------------------
        // 4. Mock a ClientVisitor and define its behaviour.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<DummyClient> visitor =
                mock(ConcurrentServerRunner.ClientVisitor.class);

        // visitor.visit("client1") succeeds
        doNothing().when(visitor).visit(argThat(c -> "client1".equals(c.toString())));
        // visitor.visit("client2") throws RuntimeException
        doThrow(new RuntimeException("boom"))
                .when(visitor).visit(argThat(c -> "client2".equals(c.toString())));

        // --------------------------------------------------------------------
        // 5. Execute the method under test.
        // --------------------------------------------------------------------
        runner.accept(visitor);

        // --------------------------------------------------------------------
        // 6. Verify interactions.
        // --------------------------------------------------------------------
        verify(visitor, times(1)).visit(argThat(c -> "client1".equals(c.toString())));
        verify(visitor, times(1)).visit(argThat(c -> "client2".equals(c.toString())));

        // The runner inherits addError from ContextAwareBase; we verify that it
        // was called with a message that contains the failing client name and
        // the exception message.
        verify(runner, times(1)).addError(Mockito.matches("client2: .*boom.*"));
    }
}
