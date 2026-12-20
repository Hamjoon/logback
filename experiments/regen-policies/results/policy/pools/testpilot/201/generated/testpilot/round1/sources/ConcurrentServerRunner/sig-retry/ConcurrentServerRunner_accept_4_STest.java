package ch.qos.logback.core.net.server;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.Executor;

/**
 * Test class for {@link ConcurrentServerRunner#accept(Object)}.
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
        // Mock the required collaborators for the abstract runner.
        ServerListener<Client> listener = Mockito.mock(ServerListener.class);
        Executor executor = Mockito.mock(Executor.class);

        // Create a minimal concrete instance of the abstract ConcurrentServerRunner.
        // Only the abstract methods are implemented; the actual server logic is not needed
        // for this test because we are only checking argument validation.
        ConcurrentServerRunner<Client> runner = new ConcurrentServerRunner<Client>(listener, executor) {
            @Override
            protected Client createClient(java.net.Socket socket) {
                // Not used in this test.
                return null;
            }

            @Override
            protected void configureClient(Client client) {
                // No‑op – configuration is irrelevant for this test.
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
