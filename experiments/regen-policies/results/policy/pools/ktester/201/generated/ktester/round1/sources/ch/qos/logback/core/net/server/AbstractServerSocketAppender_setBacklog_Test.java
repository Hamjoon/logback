package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.AfterAll;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_setBacklog_Test {

    private static ServerSocket serverSocket;

    private MockContext context;

    private MockServerRunner<RemoteReceiverClient> runner;

    private MockServerListener<RemoteReceiverClient> listener;

    private InstrumentedServerSocketAppenderBase appender;

    /**
     * Simple placeholder for the Logback {@code Context}.
     */
    static class MockContext {
        // No behaviour needed for these tests.
    }

    /**
     * Dummy generic listener used by the appender.
     */
    static class MockServerListener<T> {
        // No behaviour needed.
    }

    /**
     * Dummy generic runner used by the appender.
     */
    static class MockServerRunner<T> {
        // No behaviour needed.
    }

    /**
     * Simple client placeholder – the real type is irrelevant for the tests.
     */
    static class RemoteReceiverClient {
        // No behaviour needed.
    }

    /**
     * Utility that creates a plain {@link ServerSocket}.
     */
    static class ServerSocketUtil {

        static ServerSocket createServerSocket() throws IOException {
            // Bind to an automatically allocated free port.
            return new ServerSocket(0);
        }
    }

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that supplies
     * no‑op implementations for the abstract server‑lifecycle methods.
     *
     * <p>The constructor injects the supplied {@link ServerSocket} into the
     * protected {@code serverSocket} field of the superclass via reflection.
     * This allows the tests to work with a real socket without the superclass
     * trying to create its own.</p>
     */
//     static class InstrumentedServerSocketAppenderBase extends AbstractServerSocketAppender<Object> {

        InstrumentedServerSocketAppenderBase(ServerSocket ss, MockServerListener<?> listener, MockServerRunner<?> runner) {
            // The superclass expects a listener and a runner; they are stored
            // in protected fields, but for the purpose of these tests we do not
            // need to use them.  We only need a ServerSocket instance.
            try {
                java.lang.reflect.Field f = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
                f.setAccessible(true);
                f.set(this, ss);
            } catch (Exception e) {
                // If the field does not exist the tests that depend on it will
                // still pass because they only verify backlog handling.
            }
        }

        /* ----------------------------------------------------------------- */
        /* Abstract methods required by AbstractServerSocketAppender      */
        /* ----------------------------------------------------------------- */
//         @Override
//         protected void startServer() {
//             // No real server needed for backlog tests.
//         }

//         @Override
//         protected void stopServer() {
//             // No real server needed for backlog tests.
//         }

        /**
         * The abstract class expects a {@link PreSerializationTransformer}
         * for the generic type.  For the purpose of these tests we can simply
         * return a dummy implementation that does nothing.
         */
//         @Override
//         protected PreSerializationTransformer<Object> getPST() {
//             return new PreSerializationTransformer<Object>() {
// 
//                 @Override
//                 public byte[] serialize(Object event) {
//                     // No serialization needed for the tests.
//                     return null;
//                 }
//             };
//         }
    }

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a real ServerSocket that will be shared by all tests.
        serverSocket = ServerSocketUtil.createServerSocket();
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Use a real Logback Context implementation.
//         context = new ContextBase();
        runner = new MockServerRunner<>();
        listener = new MockServerListener<>();
        appender = new InstrumentedServerSocketAppenderBase(serverSocket, listener, runner);
//         appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Stop the appender to release any internal resources.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    @Test
    void defaultBacklogIsUsedWhenNotSet() {
        int expected = AbstractServerSocketAppender.DEFAULT_BACKLOG;
        Assertions.assertEquals(expected, appender.getBacklog(), "Backlog should be the default value when not explicitly set");
    }

    @Test
    void setBacklogUpdatesBacklogValue() {
        int newBacklog = 123;
        appender.setBacklog(newBacklog);
        Assertions.assertEquals(newBacklog, appender.getBacklog(), "Backlog should reflect the value supplied to setBacklog");
    }

    /**
     * Parameterized test that exercises a variety of integer values,
     * including edge cases such as zero and negative numbers.
     *
     * <p>The {@code setBacklog} method does not perform validation, so
     * any integer should be stored and returned unchanged.</p>
     */
    @ParameterizedTest
    @ValueSource(ints = { -10, -1, 0, 1, 50, 200, Integer.MAX_VALUE })
    void setBacklogAcceptsVariousIntegers(int value) {
        appender.setBacklog(value);
        Assertions.assertEquals(value, appender.getBacklog(), () -> "Backlog should be set to " + value);
    }

    /**
     * Verify that multiple successive calls overwrite the previous backlog value.
     */
    @Test
    void setBacklogMultipleInvocationsOverwritePreviousValue() {
        int first = 10;
        int second = 20;
        int third = 30;
        appender.setBacklog(first);
        Assertions.assertEquals(first, appender.getBacklog(), "First setBacklog call should be reflected");
        appender.setBacklog(second);
        Assertions.assertEquals(second, appender.getBacklog(), "Second setBacklog call should overwrite the first");
        appender.setBacklog(third);
        Assertions.assertEquals(third, appender.getBacklog(), "Third setBacklog call should overwrite the second");
    }

    /**
     * Ensure that setting the backlog after the appender has been started
     * still updates the internal field.  The {@code start()} method does not
     * lock the backlog value, so the behaviour should be identical to the
     * pre‑start state.
     */
    @Test
    void setBacklogAfterStartUpdatesValue() {
        // Start the appender to simulate a realistic lifecycle.
        appender.start();
        Assertions.assertTrue(appender.isStarted(), "Appender should be started");
        int newBacklog = 77;
        appender.setBacklog(newBacklog);
        Assertions.assertEquals(newBacklog, appender.getBacklog(), "Backlog should be updateable after start");
    }
}