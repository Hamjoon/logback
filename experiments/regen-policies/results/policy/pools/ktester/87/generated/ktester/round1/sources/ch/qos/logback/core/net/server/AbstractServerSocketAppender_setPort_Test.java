package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;
import javax.net.ServerSocketFactory;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.Executor;
import java.util.stream.Stream;

class AbstractServerSocketAppender_setPort_Test {

    private TestAppender appender;

    /**
     * Concrete subclass providing stub implementations for the abstract members.
     * Only the {@code setPort}/{@code getPort} behaviour is exercised, so the
     * other methods return dummy values or no‑ops.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        TestAppender() {
            super();
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for setPort tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No processing required for this test
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // Dummy listener – not used in these tests
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            // Dummy runner – not used in these tests
            return null;
        }

        @Override
        protected InetAddress getInetAddress() throws UnknownHostException {
            // Use localhost for simplicity
            return InetAddress.getByName("127.0.0.1");
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Default factory is sufficient for the test scope
            return ServerSocketFactory.getDefault();
        }

        @Override
        public void start() {
            // No real start logic needed for setPort testing
            this.started = true;
        }

        @Override
        public void stop() {
            // No real stop logic needed for setPort testing
            this.started = false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // The AbstractAppenderBase requires a context; a mock or simple stub is enough.
        appender.setContext(new ch.qos.logback.core.ContextBase());
    }

    /**
     * Supplies the various integer values required by the JSON test cases:
     * typical positive, zero, negative, Integer.MAX_VALUE, Integer.MIN_VALUE,
     * and the highest valid TCP/UDP port (65535).
     */
    private static Stream<Arguments> singlePortProvider() {
        return Stream.of(// typical positive
        Arguments.of(8080, 8080), // zero
        Arguments.of(0, 0), // negative (no validation)
        Arguments.of(-1, -1), // max int
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // min int
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE), // upper bound of TCP/UDP ports
        Arguments.of(65535, 65535));
    }

    @Test
    void setPortAssignsGivenValue() {
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals(expectedPort, appender.getPort(), "getPort() should return the value supplied to setPort()");
    }

    @Test
    void setPortCanBeChangedMultipleTimes() {
        int firstPort = 8080;
        int secondPort = 9090;
        appender.setPort(firstPort);
        assertEquals(firstPort, appender.getPort(), "First call to setPort should be reflected by getPort");
        appender.setPort(secondPort);
        assertEquals(secondPort, appender.getPort(), "Second call to setPort should overwrite the previous value");
    }

    /**
     * Verifies that a single call to {@code setPort} stores the exact integer
     * supplied, regardless of its sign or magnitude.
     */
    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() == {1}")
    @MethodSource("singlePortProvider")
    void setPortStoresExactValue(int port, int expected) {
        appender.setPort(port);
        assertEquals(expected, appender.getPort(), "getPort() should return the value supplied to setPort()");
    }

    /**
     * Ensures that a second invocation of {@code setPort} overwrites the
     * previously stored value.
     */
    @Test
    void setPortCanBeOverwritten() {
        int firstPort = 1234;
        int secondPort = 5678;
        appender.setPort(firstPort);
        assertEquals(firstPort, appender.getPort(), "First call to setPort should be reflected by getPort()");
        appender.setPort(secondPort);
        assertEquals(secondPort, appender.getPort(), "Second call to setPort should overwrite the previous value");
    }
}
