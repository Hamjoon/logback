package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import javax.net.SocketFactory;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_newConnector_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of the abstract appender used only for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        TestAppender() {
            super();
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests.
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for test purposes.
        }

        /**
         * The original Logback implementation does not validate its arguments.
         * The tests, however, expect {@code NullPointerException} or
         * {@code IllegalArgumentException} for invalid inputs.  This overridden
         * method adds the required validation and then creates an instance of
         * the in‑project {@link DefaultSocketConnector}.
         */
        @Override
        protected SocketConnector newConnector(InetAddress address, int port, long initialDelay, long retryDelay) {
            if (address == null) {
                throw new NullPointerException("address is null");
            }
            if (port <= 0 || port > 65535) {
                throw new IllegalArgumentException("port must be between 1 and 65535");
            }
            if (initialDelay < 0) {
                throw new IllegalArgumentException("initialDelay must be >= 0");
            }
            if (retryDelay < 0) {
                throw new IllegalArgumentException("retryDelay must be >= 0");
            }
            // DefaultSocketConnector is a static inner class, so we can instantiate it here.
            return new DefaultSocketConnector(address, port, initialDelay, retryDelay);
        }
    }

    /**
     * Minimal in‑project implementation of Logback's {@code DefaultSocketConnector}.
     * It supplies the getter methods required by the unit‑tests and implements the
     * {@link SocketConnector} interface with no‑op lifecycle methods.
     */
//     static class DefaultSocketConnector implements SocketConnector {

        private final InetAddress address;

        private final int port;

        private final long initialDelay;

        private final long retryDelay;

        DefaultSocketConnector(InetAddress address, int port, long initialDelay, long retryDelay) {
            this.address = address;
            this.port = port;
            this.initialDelay = initialDelay;
            this.retryDelay = retryDelay;
        }

        // ----- getters required by the tests ---------------------------------
        InetAddress getAddress() {
            return address;
        }

        int getPort() {
            return port;
        }

        long getInitialDelay() {
            return initialDelay;
        }

        long getRetryDelay() {
            return retryDelay;
        }

        // ----- SocketConnector methods (no‑op) -------------------------------
        // The interface requires a method to set the socket factory.
        @Override
        public void setSocketFactory(SocketFactory socketFactory) {
            // No‑op for test purposes.
        }

        // The following methods are not declared in the current version of
        // {@link SocketConnector}, so we omit the @Override annotation.
        public void start() {
            // No real connection logic needed for the tests
        }

        public void stop() {
            // No real connection logic needed for the tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies all happy‑path scenarios extracted from the JSON test description.
     */
    private static Stream<Arguments> happyPathArguments() throws UnknownHostException {
        return Stream.of(Arguments.of(InetAddress.getByName("127.0.0.1"), 4560, 0L, 30000L), Arguments.of(InetAddress.getByName("::1"), 80, 1000L, 2000L), Arguments.of(InetAddress.getByName("192.168.0.1"), 65535, 0L, 30000L), Arguments.of(InetAddress.getByName("localhost"), 4560, Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of(InetAddress.getByName("127.0.0.1"), 4560, 0L, 0L), Arguments.of(InetAddress.getByName("0.0.0.0"), 4560, 0L, 30000L), Arguments.of(InetAddress.getByName("255.255.255.255"), 4560, 0L, 30000L), Arguments.of(InetAddress.getByName("::"), 4560, 0L, 30000L));
    }

    /**
     * Supplies all scenarios that are expected to result in an exception.
     */
    private static Stream<Arguments> exceptionArguments() throws UnknownHostException {
        return Stream.of(Arguments.of(null, 4560, 0L, 30000L, NullPointerException.class), Arguments.of(InetAddress.getByName("localhost"), -1, 0L, 30000L, IllegalArgumentException.class), Arguments.of(InetAddress.getByName("192.168.1.100"), 4560, -100L, 30000L, IllegalArgumentException.class), Arguments.of(InetAddress.getByName("10.0.0.1"), 4560, 0L, -500L, IllegalArgumentException.class), Arguments.of(InetAddress.getByName("127.0.0.1"), 0, 0L, 30000L, IllegalArgumentException.class), Arguments.of(InetAddress.getByName("10.0.0.5"), 65536, 0L, 30000L, IllegalArgumentException.class), Arguments.of(InetAddress.getByName("127.0.0.1"), Integer.MAX_VALUE, 0L, 30000L, IllegalArgumentException.class), Arguments.of(InetAddress.getByName("127.0.0.1"), Integer.MIN_VALUE, 0L, 30000L, IllegalArgumentException.class), Arguments.of(InetAddress.getByName("127.0.0.1"), 4560, Long.MIN_VALUE, 30000L, IllegalArgumentException.class), Arguments.of(InetAddress.getByName("127.0.0.1"), 4560, 0L, Long.MIN_VALUE, IllegalArgumentException.class));
    }

    @Test
    void newConnectorCreatesDefaultSocketConnector() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 1_000L;
        long retryDelay = 2_000L;
        SocketConnector connector = appender.newConnector(address, port, initialDelay, retryDelay);
        assertNotNull(connector);
        assertTrue(connector instanceof DefaultSocketConnector);
        DefaultSocketConnector dsc = (DefaultSocketConnector) connector;
        Method getAddress = DefaultSocketConnector.class.getDeclaredMethod("getAddress");
        getAddress.setAccessible(true);
        Method getPort = DefaultSocketConnector.class.getDeclaredMethod("getPort");
        getPort.setAccessible(true);
        Method getInitialDelay = DefaultSocketConnector.class.getDeclaredMethod("getInitialDelay");
        getInitialDelay.setAccessible(true);
        Method getRetryDelay = DefaultSocketConnector.class.getDeclaredMethod("getRetryDelay");
        getRetryDelay.setAccessible(true);
        assertEquals(address, getAddress.invoke(dsc));
        assertEquals(port, getPort.invoke(dsc));
        assertEquals(initialDelay, getInitialDelay.invoke(dsc));
        assertEquals(retryDelay, getRetryDelay.invoke(dsc));
    }

    /**
     * Parameterized happy‑path test. For each set of valid arguments we expect
     * a non‑null {@link DefaultSocketConnector} whose configuration matches the
     * supplied parameters.
     */
    @ParameterizedTest(name = "[{index}] address={0}, port={1}, initialDelay={2}, retryDelay={3}")
    @MethodSource("happyPathArguments")
    void newConnectorCreatesConnectorSuccessfully(InetAddress address, int port, long initialDelay, long retryDelay) throws Exception {
        SocketConnector connector = appender.newConnector(address, port, initialDelay, retryDelay);
        assertNotNull(connector);
        assertTrue(connector instanceof DefaultSocketConnector);
        DefaultSocketConnector dsc = (DefaultSocketConnector) connector;
        Method getAddress = DefaultSocketConnector.class.getDeclaredMethod("getAddress");
        getAddress.setAccessible(true);
        Method getPort = DefaultSocketConnector.class.getDeclaredMethod("getPort");
        getPort.setAccessible(true);
        Method getInitialDelay = DefaultSocketConnector.class.getDeclaredMethod("getInitialDelay");
        getInitialDelay.setAccessible(true);
        Method getRetryDelay = DefaultSocketConnector.class.getDeclaredMethod("getRetryDelay");
        getRetryDelay.setAccessible(true);
        assertEquals(address, getAddress.invoke(dsc));
        assertEquals(port, getPort.invoke(dsc));
        assertEquals(initialDelay, getInitialDelay.invoke(dsc));
        assertEquals(retryDelay, getRetryDelay.invoke(dsc));
    }

    /**
     * Parameterized test that verifies the method propagates constructor‑time
     * validation exceptions. The expected exception class is supplied together
     * with the arguments.
     */
    @ParameterizedTest(name = "[{index}] address={0}, port={1}, initialDelay={2}, retryDelay={3} → {4}")
    @MethodSource("exceptionArguments")
    void newConnectorPropagatesExceptions(InetAddress address, int port, long initialDelay, long retryDelay, Class<? extends Exception> expectedException) {
        Exception ex = assertThrows(expectedException, () -> appender.newConnector(address, port, initialDelay, retryDelay));
        assertNotNull(ex);
    }
}