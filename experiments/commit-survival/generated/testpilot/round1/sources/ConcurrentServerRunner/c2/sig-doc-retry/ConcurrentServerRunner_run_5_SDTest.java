package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ConcurrentServerRunner#run()}.
 */
public class ConcurrentServerRunner_run_5_SDTest {

    /**
     * A thin subclass that records whether {@code addError} has been invoked.
     */
    private static class TestRunner extends ConcurrentServerRunner {

        volatile boolean errorCalled = false;

        @Override
        public void addError(String msg, Throwable ex) {
            errorCalled = true;
            // delegate to the original implementation so that any internal state stays consistent
            super.addError(msg, ex);
        }

        /**
         * {@link ConcurrentServerRunner} requires subclasses to implement this method.
         * For the purpose of this test we do not need any special client configuration,
         * so a no‑op implementation is sufficient.
         */
        @Override
        protected void configureClient(Client client) {
            // no‑op
        }
    }

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a ServerSocket that throws IOException on accept()
        // -----------------------------------------------------------------
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Mockito.when(mockServerSocket.accept()).thenThrow(new IOException("simulated accept failure"));

        // -----------------------------------------------------------------
        // Arrange – the runner instance with the mocked ServerSocket
        // -----------------------------------------------------------------
        TestRunner runner = new TestRunner();

        // The serverSocket field in ConcurrentServerRunner is private; inject the mock via reflection
        Field ssField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(runner, mockServerSocket);

        // Ensure the runner is not marked as stopped so that the exception path is exercised
        Field stoppedField = ConcurrentServerRunner.class.getDeclaredField("stopped");
        stoppedField.setAccessible(true);
        stoppedField.setBoolean(runner, false);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        runner.run();

        // -----------------------------------------------------------------
        // Assert – verify that addError was called because accept() failed
        // -----------------------------------------------------------------
        assertTrue("addError should have been invoked when accept() throws IOException",
                runner.errorCalled);
    }
}
