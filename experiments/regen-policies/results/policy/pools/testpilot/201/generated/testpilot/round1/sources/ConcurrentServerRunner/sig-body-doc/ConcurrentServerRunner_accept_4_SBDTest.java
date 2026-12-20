package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests the {@code accept(ClientVisitor<T>)} method of {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunner_accept_4_SBDTest {

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner} that
     * allows us to control the client collection and capture error messages.
     */
    static class TestConcurrentServerRunner extends ConcurrentServerRunner<Integer> {
        final List<Integer> clientList = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override
        protected Collection<Integer> copyClients() {
            // Return a fresh copy to mimic the real implementation.
            return new ArrayList<>(clientList);
        }

        @Override
        public void addError(String msg) {
            // Capture error messages for assertions.
            errors.add(msg);
        }
    }

    @Test
    public void testAccept() {
        // Arrange: create runner with three clients.
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner();
        runner.clientList.addAll(Arrays.asList(1, 2, 3));

        // Create a mock visitor. Make it throw on client 2.
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<Integer> visitor =
                Mockito.mock(ConcurrentServerRunner.ClientVisitor.class);
        Mockito.doThrow(new RuntimeException("boom")).when(visitor).visit(2);

        // Act: invoke the method under test.
        runner.accept(visitor);

        // Assert: each client should have been visited.
        Mockito.verify(visitor).visit(1);
        Mockito.verify(visitor).visit(2);
        Mockito.verify(visitor).visit(3);

        // The RuntimeException for client 2 must have been caught and logged via addError.
        assertThat(runner.errors, Matchers.hasSize(1));
        String errorMsg = runner.errors.get(0);
        assertThat(errorMsg, Matchers.containsString("2"));
        assertThat(errorMsg, Matchers.containsString("boom"));
    }
}
