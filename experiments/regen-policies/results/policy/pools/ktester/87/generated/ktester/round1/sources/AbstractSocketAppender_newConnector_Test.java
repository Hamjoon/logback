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
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_newConnector_Test {

    private TestAppender appender;

    /**
     * Concrete appender used only for exercising the protected {@code newConnector} method.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        TestAppender() {
            // The original AbstractSocketAppender has a protected constructor that
            // expects a QueueFactory and an ObjectWriterFactory. Those factories are
            // not relevant for the newConnector tests, so we pass dummy implementations.
            super(new QueueFactory(), new ObjectWriterFactory());
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No transformation needed for the test
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing needed for the test
        }

        /**
         * Expose the protected {@code newConnector} method for the test.
         */
        SocketConnector createConnector(InetAddress address, int port, long initialDelay, long retryDelay) {
            return newConnector(address, port, initialDelay, retryDelay);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in larger test suites.
        appender = null;
    }

    /**
     * Supplies the data for {@link #testValidParameters(...)}.
     *
     * The cases correspond to the JSON group {@code testValidParameters}.
     */
    private static Stream<Arguments> validParametersProvider() throws UnknownHostException {
        return Stream.of(// Happy‑path test with typical default values
        Arguments.of(InetAddress.getByName("127.0.0.1"), 4560, 0L, 30000L), // Edge case: port 0 (system‑assigned) and retryDelay 0
        Arguments.of(InetAddress.getByName("::1"), 0, 1000L, 0L), // Boundary test: max TCP port and very large delay values
        Arguments.of(InetAddress.getByName("192.168.1.100"), 65535, 2_147_483_647L, 2_147_483_647L));
    }

    private static Stream<Arguments> invalidPortProvider() {
        return Stream.of(// Negative port number
        Arguments.of(InetAddress.getLoopbackAddress(), -1, 0L, 30000L), // Port greater than 65535
        Arguments.of(InetAddress.getLoopbackAddress(), 70_000, 0L, 30000L));
    }

    private static Stream<Arguments> negativeDelayProvider() {
        return Stream.of(// Negative initialDelay
        Arguments.of(InetAddress.getLoopbackAddress(), 4560, -100L, 30000L), // Negative retryDelay
        Arguments.of(InetAddress.getLoopbackAddress(), 4560, 0L, -5000L));
    }

    @Test
    void newConnector_returnsDefaultSocketConnectorWithGivenParameters() throws UnknownHostException {
        // GIVEN
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 100L;
        long retryDelay = 200L;
        // WHEN
        SocketConnector connector = appender.createConnector(address, port, initialDelay, retryDelay);
        // THEN
        assertNotNull(connector, "Connector should not be null");
        assertTrue(connector instanceof DefaultSocketConnector, "Connector should be an instance of DefaultSocketConnector");
        // Verify that the connector holds the expected configuration.
        // DefaultSocketConnector does not expose its fields publicly, so we use reflection.
        DefaultSocketConnector dsc = (DefaultSocketConnector) connector;
        assertEquals(address, getField(dsc, "address"));
        assertEquals(Integer.valueOf(port), getField(dsc, "port"));
        assertEquals(Long.valueOf(initialDelay), getField(dsc, "initialDelay"));
        assertEquals(Long.valueOf(retryDelay), getField(dsc, "retryDelay"));
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param fieldName the name of the field
     * @return the field value
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (T) field.get(target);
        } catch (ReflectiveOperationException e) {
            fail("Unable to access field '" + fieldName + "' on " + target.getClass(), e);
            // Unreachable – fail() throws AssertionError
            return null;
        }
    }

    /**
     * Reads a private field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @param <T>       expected type of the field
     * @return the field value
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (ReflectiveOperationException e) {
            fail("Unable to access field '" + fieldName + "' on " + target.getClass(), e);
            // Unreachable – fail() throws AssertionError
            return null;
        }
    }

    /**
     * Parameterized test that verifies a {@link DefaultSocketConnector} is created
     * and that all supplied arguments are stored unchanged.
     */
    @ParameterizedTest(name = "[{index}] address={0}, port={1}, initialDelay={2}, retryDelay={3}")
    @MethodSource("validParametersProvider")
    void testValidParameters(InetAddress address, int port, long initialDelay, long retryDelay) {
        // WHEN
        SocketConnector connector = appender.createConnector(address, port, initialDelay, retryDelay);
        // THEN
        assertNotNull(connector, "Connector should not be null");
        assertTrue(connector instanceof DefaultSocketConnector, "Connector should be an instance of DefaultSocketConnector");
        DefaultSocketConnector dsc = (DefaultSocketConnector) connector;
        assertEquals(address, getPrivateField(dsc, "address"));
        assertEquals(Integer.valueOf(port), getPrivateField(dsc, "port"));
        assertEquals(Long.valueOf(initialDelay), getPrivateField(dsc, "initialDelay"));
        assertEquals(Long.valueOf(retryDelay), getPrivateField(dsc, "retryDelay"));
    }

    @Test
    void testNullAddress() {
        // GIVEN
        InetAddress address = null;
        int port = 4560;
        long initialDelay = 0L;
        long retryDelay = 30000L;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.createConnector(address, port, initialDelay, retryDelay), "Passing a null InetAddress should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] port={1}")
    @MethodSource("invalidPortProvider")
    void testInvalidPort(InetAddress address, int port, long initialDelay, long retryDelay) {
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> appender.createConnector(address, port, initialDelay, retryDelay), "Invalid port values should cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] initialDelay={2}, retryDelay={3}")
    @MethodSource("negativeDelayProvider")
    void testNegativeDelays(InetAddress address, int port, long initialDelay, long retryDelay) {
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> appender.createConnector(address, port, initialDelay, retryDelay), "Negative delay values should cause IllegalArgumentException");
    }
}
