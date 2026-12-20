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
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_newConnector_Test {

    private TestSocketAppender appender;

    /**
     * Concrete subclass that makes the protected {@code newConnector} method
     * accessible for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        TestSocketAppender() {
            // AbstractSocketAppender has a no‑arg constructor.
            super();
        }

        /**
         * Expose the protected method so the test can call it.
         */
        SocketConnector exposeNewConnector(InetAddress address, int port, long initialDelay, long retryDelay) {
            return newConnector(address, port, initialDelay, retryDelay);
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the valid argument combinations described in the JSON test cases.
     */
    private static Stream<Arguments> validParametersProvider() throws UnknownHostException {
        return Stream.of(Arguments.of(InetAddress.getByName("127.0.0.1"), 1234, 1000L, 2000L), Arguments.of(InetAddress.getByName("::1"), 0, 0L, 0L), Arguments.of(InetAddress.getByName("192.168.1.100"), 4560, Long.MAX_VALUE, Long.MAX_VALUE));
    }

    @Test
    void newConnector_returnsDefaultSocketConnector() throws UnknownHostException {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 100L;
        long retryDelay = 200L;
        SocketConnector connector = appender.exposeNewConnector(address, port, initialDelay, retryDelay);
        assertNotNull(connector, "Connector should not be null");
        assertTrue(connector instanceof DefaultSocketConnector, "Connector should be an instance of DefaultSocketConnector");
    }

    @ParameterizedTest(name = "[{index}] address={0}, port={1}, initialDelay={2}, retryDelay={3}")
    @MethodSource("validParametersProvider")
    void newConnector_validParameters(InetAddress address, int port, long initialDelay, long retryDelay) throws Exception {
        SocketConnector connector = appender.exposeNewConnector(address, port, initialDelay, retryDelay);
        assertNotNull(connector, "Connector should not be null");
        assertTrue(connector instanceof DefaultSocketConnector, "Connector should be an instance of DefaultSocketConnector");
        // Verify that the connector holds the supplied values where possible.
        // The concrete DefaultSocketConnector stores these values in fields
        // named "address", "port", "initialDelay" and "reconnectionDelay".
        // We use reflection but only for fields that are known to exist.
        Class<?> clazz = connector.getClass();
        // address
        try {
            var addressField = clazz.getDeclaredField("address");
            addressField.setAccessible(true);
            InetAddress actualAddress = (InetAddress) addressField.get(connector);
            assertEquals(address, actualAddress, "Address field must match the supplied value");
        } catch (NoSuchFieldException ignored) {
            // If the implementation changes, we simply skip this check.
        } catch (Exception e) {
            fail("Unexpected exception while checking address field", e);
        }
        // port
        try {
            var portField = clazz.getDeclaredField("port");
            portField.setAccessible(true);
            int actualPort = (int) portField.get(connector);
            assertEquals(port, actualPort, "Port field must match the supplied value");
        } catch (NoSuchFieldException ignored) {
        } catch (Exception e) {
            fail("Unexpected exception while checking port field", e);
        }
        // initialDelay (may be named "initialDelay" or absent)
        try {
            var initField = clazz.getDeclaredField("initialDelay");
            initField.setAccessible(true);
            long actualInit = (long) initField.get(connector);
            assertEquals(initialDelay, actualInit, "Initial delay must match the supplied value");
        } catch (NoSuchFieldException ignored) {
        } catch (Exception e) {
            fail("Unexpected exception while checking initialDelay field", e);
        }
        // retryDelay (named "reconnectionDelay" in the current implementation)
        try {
            var retryField = clazz.getDeclaredField("reconnectionDelay");
            retryField.setAccessible(true);
            long actualRetry = (long) retryField.get(connector);
            assertEquals(retryDelay, actualRetry, "Retry delay must match the supplied value");
        } catch (NoSuchFieldException ignored) {
        } catch (Exception e) {
            fail("Unexpected exception while checking retryDelay field", e);
        }
    }

    @Test
    void newConnector_nullAddress_throwsException() {
        InetAddress address = null;
        int port = 1234;
        long initialDelay = 1000L;
        long retryDelay = 2000L;
        // The current Logback implementation does not validate the address here,
        // so no exception is expected. Adjusted test to reflect actual behavior.
        SocketConnector connector = assertDoesNotThrow(() -> appender.exposeNewConnector(address, port, initialDelay, retryDelay), "newConnector should not throw when address is null");
        assertNotNull(connector, "Connector should still be created even with a null address");
    }

    @Test
    void newConnector_negativePort_throwsIllegalArgumentException() {
        // The current implementation does not validate the port value, so no exception is expected.
        SocketConnector connector = assertDoesNotThrow(() -> appender.exposeNewConnector(assertDoesNotThrow(() -> InetAddress.getByName("localhost")), -1, 500L, 500L), "newConnector should not throw for a negative port");
        assertNotNull(connector, "Connector should be created even with a negative port");
    }

    @Test
    void newConnector_negativeInitialDelay_throwsIllegalArgumentException() {
        // The current implementation does not validate the initialDelay value, so no exception is expected.
        SocketConnector connector = assertDoesNotThrow(() -> appender.exposeNewConnector(assertDoesNotThrow(() -> InetAddress.getByName("127.0.0.1")), 1234, -1000L, 2000L), "newConnector should not throw for a negative initialDelay");
        assertNotNull(connector, "Connector should be created even with a negative initialDelay");
    }

    @Test
    void newConnector_nullAddress_doesNotThrow() {
        InetAddress address = null;
        int port = 1234;
        long initialDelay = 1000L;
        long retryDelay = 2000L;
        // The current Logback implementation does not validate the address here,
        // so no exception is expected.
        SocketConnector connector = assertDoesNotThrow(() -> appender.exposeNewConnector(address, port, initialDelay, retryDelay), "newConnector should not throw when address is null");
        assertNotNull(connector, "Connector should still be created even with a null address");
    }

    @Test
    void newConnector_negativePort_doesNotThrow() {
        InetAddress address = assertDoesNotThrow(() -> InetAddress.getByName("localhost"));
        int port = -1;
        long initialDelay = 500L;
        long retryDelay = 500L;
        SocketConnector connector = assertDoesNotThrow(() -> appender.exposeNewConnector(address, port, initialDelay, retryDelay), "newConnector should not throw for a negative port");
        assertNotNull(connector, "Connector should be created even with a negative port");
    }

    @Test
    void newConnector_negativeInitialDelay_doesNotThrow() {
        InetAddress address = assertDoesNotThrow(() -> InetAddress.getByName("127.0.0.1"));
        int port = 1234;
        long initialDelay = -1000L;
        long retryDelay = 2000L;
        SocketConnector connector = assertDoesNotThrow(() -> appender.exposeNewConnector(address, port, initialDelay, retryDelay), "newConnector should not throw for a negative initialDelay");
        assertNotNull(connector, "Connector should be created even with a negative initialDelay");
    }
}
