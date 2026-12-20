package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.util.ArrayList;
import java.util.Collection;

/**
 * Tests the {@code accept(ClientVisitor<T>)} method of {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunner_accept_4_SBDTest {

    /**
     * Minimal concrete {@link ConcurrentServerRunner.Client} implementation.
     */
    static class DummyClient implements ConcurrentServerRunner.Client {
        final int id;

        DummyClient(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return String.valueOf(id);
        }
    }

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner} that
     * allows us to control the client collection and capture error messages.
     */
    static class TestConcurrentServerRunner extends ConcurrentServerRunner<DummyClient> {

        final List<DummyClient> clientList = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override
        protected Collection<DummyClient> copyClients() {
            // Return a fresh copy to mimic the real implementation.
            return new ArrayList<>(clientList);
        }

        @Override
        public void addError(String msg) {
            // Capture error messages for assertions.
            errors.add(msg);
        }

        @Override
        protected void configureClient(DummyClient client) {
            // No configuration needed for the test.
        }
    }

    @Test
    public void testAccept() {
        // Arrange: create runner with three clients.
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner();
        DummyClient c1 = new DummyClient(1);
        DummyClient c2 = new DummyClient(2);
        DummyClient c3 = new DummyClient(3);
        runner.clientList.add(c1);
        runner.clientList.add(c2);
        runner.clientList.add(c3);

        // Create a mock visitor. Make it throw on client 2.
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<DummyClient> visitor =
                Mockito.mock(ConcurrentServerRunner.ClientVisitor.class);
        Mockito.doAnswer(invocation -> {
            DummyClient client = invocation.getArgument(0);
            if (client.id == 2) {
                throw new RuntimeException("boom");
            }
            return null;
        }).when(visitor).visit(Mockito.any());

        // Act: invoke the method under test.
        runner.accept(visitor);

        // Assert: each client should have been visited in order.
        InOrder inOrder = Mockito.inOrder(visitor);
        inOrder.verify(visitor).visit(c1);
        inOrder.verify(visitor).visit(c2);
        inOrder.verify(visitor).visit(c3);

        // The RuntimeException for client 2 must have been caught and logged via addError.
        assertThat(runner.errors, Matchers.hasSize(1));
        String errorMsg = runner.errors.get(0);
        assertThat(errorMsg, Matchers.containsString("2"));
        assertThat(errorMsg, Matchers.containsString("boom"));
    }
}
