package ch.qos.logback.core.net.server;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ConcurrentServerRunner.ClientVisitor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test class for {@link ConcurrentServerRunner#accept(ClientVisitor)}.
 *
 * The test verifies that the method validates its argument and throws a
 * {@link NullPointerException} when a {@code null} visitor is supplied.
 *
 * This behaviour is part of the contract of {@code accept(...)} – it must not
 * accept a {@code null} visitor because the method would otherwise attempt to
 * invoke {@code visitor.visit(...)} on a {@code null} reference.
 */
public class ConcurrentServerRunner_accept_4_STest {

    @Test(expected = NullPointerException.class)
    public void testAccept_nullVisitor() {
        // Create a minimal concrete instance of the abstract ConcurrentServerRunner.
        // Only the abstract methods are implemented; the actual server logic is not needed
        // for this test because we are only checking argument validation.
        ConcurrentServerRunner<Object> runner = new ConcurrentServerRunner<Object>() {
            @Override
            protected Object createClient(java.net.Socket socket) {
                // Not used in this test.
                return null;
            }

            @Override
            public void run() {
                // No‑op – server thread is not started in this test.
            }
        };

        // The call must throw NullPointerException because the visitor argument is null.
        runner.accept(null);
    }
}
