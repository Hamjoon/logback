package ch.qos.logback.core.net.server;

import static org.junit.jupiter.api.Assertions.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import javax.net.ServerSocketFactory;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_getBacklog_Test {

    private TestAppender appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        /**
         * Constructor that forwards the supplied socket to the super‑class.
         */
        TestAppender() {
            // No‑op constructor – the super class does not require any arguments.
        }

        /* --------------------------------------------------------------------- */
        /*  The following methods are abstract in the real class.                */
        /*  For the purpose of testing {@code getBacklog()} we can provide      */
        /*  trivial implementations that are never invoked.                     */
        /* --------------------------------------------------------------------- */
        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return null;
        }

        @Override
        protected InetAddress getInetAddress() {
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }

        /* --------------------------------------------------------------------- */
        /*  The remaining methods (append, start, stop, etc.) are inherited      */
        /*  from {@link AppenderBase} and are not needed for these tests.       */
        /* --------------------------------------------------------------------- */
        @Override
        protected void append(Object event) {
            // no‑op – not used in this test suite
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @Test
    void defaultBacklogIsReturned() {
        // The default value is defined as a public constant in the abstract class.
        int expected = AbstractServerSocketAppender.DEFAULT_BACKLOG;
        assertEquals(expected, appender.getBacklog(), "getBacklog() should return the default backlog when no value has been set");
    }

    @Test
    void setBacklogChangesReturnedValue() {
        int newBacklog = 10;
        appender.setBacklog(newBacklog);
        assertEquals(newBacklog, appender.getBacklog(), "After calling setBacklog(int) the getter must return the newly set value");
    }

    @Test
    void setBacklogAcceptsZeroAndNegativeValues() {
        // Although the real implementation does not guard against illegal values,
        // the contract of the setter is simply to store the supplied int.
        int[] edgeValues = { 0, -1, -100 };
        for (int val : edgeValues) {
            appender.setBacklog(val);
            assertEquals(val, appender.getBacklog(), "getBacklog() should reflect the exact value passed to setBacklog()");
        }
    }

    /**
     * Verify that the setter stores any integer value, including zero,
     * negative numbers and {@link Integer#MAX_VALUE}. The implementation does
     * not perform validation, so the getter must return exactly what was set.
     */
    @ParameterizedTest(name = "setBacklog({0}) → getBacklog() returns {0}")
    @ValueSource(ints = { 0, -1, -5, Integer.MAX_VALUE })
    void setBacklogAcceptsVariousValues(int value) {
        appender.setBacklog(value);
        assertEquals(value, appender.getBacklog(), "getBacklog() should reflect the exact value passed to setBacklog()");
    }
}