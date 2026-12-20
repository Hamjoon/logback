package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.PreSerializationTransformer;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getPort_Test {

    private AbstractSocketAppender<Object> appender;

    /**
     * Simple concrete implementation of {@link AbstractSocketAppender}
     * used only for exercising the {@code getPort}/{@code setPort} API.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        TestSocketAppender(QueueFactory queueFactory, ObjectWriterFactory objectWriterFactory) {
            super(queueFactory, objectWriterFactory);
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for the getPort tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op – not relevant for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // QueueFactory and ObjectWriterFactory have public no‑arg constructors
        QueueFactory queueFactory = new QueueFactory();
        ObjectWriterFactory writerFactory = new ObjectWriterFactory();
        appender = new TestSocketAppender(queueFactory, writerFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            // ensure any internal resources are released
            appender.stop();
        }
    }

    private static Stream<Arguments> basicPortBehaviorProvider() {
        return Stream.of(// default (no setPort call)
        Arguments.of(null, AbstractSocketAppender.DEFAULT_PORT, "Default port should be DEFAULT_PORT (4560)"), // explicit positive value
        Arguments.of(8080, 8080, "After setPort(8080) getPort() must return 8080"), // zero – a special but valid value
        Arguments.of(0, 0, "Setting port to 0 should be reflected by getPort()"), // negative value – no validation performed
        Arguments.of(-1, -1, "Negative port should be stored unchanged"));
    }

    private static Stream<Arguments> multipleSetPortProvider() {
        return Stream.of(Arguments.of(new int[] { 1234, 5678 }, 5678, "setPort(1234) then setPort(5678) → getPort() should be 5678"), Arguments.of(new int[] { 80, 80 }, 80, "Setting the same port twice (80) should still return 80"));
    }

    private static Stream<Arguments> extremePortValuesProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Integer.MAX_VALUE should be stored unchanged"), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "Integer.MIN_VALUE should be stored unchanged"));
    }

    private static Stream<Arguments> unrelatedSettersProvider() {
        return Stream.of(Arguments.of("remoteHost", "localhost", AbstractSocketAppender.DEFAULT_PORT, "Setting remoteHost must not change the default port"), Arguments.of("queueSize", 256, AbstractSocketAppender.DEFAULT_PORT, "Changing queueSize must not affect the stored port"), Arguments.of("reconnectionDelay", 1000L, AbstractSocketAppender.DEFAULT_PORT, "Modifying reconnectionDelay must not impact the port"));
    }

    private static Stream<Arguments> lifecycleProvider() {
        return Stream.of(// start without prior port change
        Arguments.of(null, true, false, AbstractSocketAppender.DEFAULT_PORT, "Calling start() on a fresh appender must keep default port"), // setPort before start
        Arguments.of(9999, true, false, 9999, "Port set before start() must be retained after start()"), // setPort then stop
        Arguments.of(1234, false, true, 1234, "Port set before stop() must remain unchanged after stop()"));
    }

    @Test
    @DisplayName("Default port should be DEFAULT_PORT")
    void defaultPortIsCorrect() {
        // given – appender is freshly created in @BeforeEach
        // when
        int actualPort = appender.getPort();
        // then
        assertEquals(AbstractSocketAppender.DEFAULT_PORT, actualPort, "The default port should match the constant DEFAULT_PORT");
    }

    @Test
    @DisplayName("Setting a custom port is reflected by getPort()")
    void setPortIsReflected() {
        // given
        int customPort = 12345;
        // when
        appender.setPort(customPort);
        int actualPort = appender.getPort();
        // then
        assertEquals(customPort, actualPort, "After calling setPort, getPort should return the newly set value");
    }

    /**
     * Covers the basic behavior group:
     * - default value
     * - setPort with normal, zero and negative values
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicPortBehaviorProvider")
    void basicPortBehavior(Integer portToSet, int expectedPort, String description) {
        // given
        if (portToSet != null) {
            appender.setPort(portToSet);
        }
        // when
        int actualPort = appender.getPort();
        // then
        assertEquals(expectedPort, actualPort, description);
    }

    /**
     * Verifies that the last invocation of {@code setPort} wins.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("multipleSetPortProvider")
    void multipleSetPortCalls(int[] portsToSet, int expectedPort, String description) {
        // given
        for (int p : portsToSet) {
            appender.setPort(p);
        }
        // when
        int actualPort = appender.getPort();
        // then
        assertEquals(expectedPort, actualPort, description);
    }

    /**
     * Checks that extreme integer values are stored unchanged.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("extremePortValuesProvider")
    void extremePortValues(int extremePort, int expectedPort, String description) {
        // given
        appender.setPort(extremePort);
        // when
        int actualPort = appender.getPort();
        // then
        assertEquals(expectedPort, actualPort, description);
    }

    /**
     * Ensures that other configuration setters do not affect the port value.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("unrelatedSettersProvider")
    void unrelatedSettersDoNotAffectPort(String setterName, Object value, int expectedPort, String description) {
        // given – invoke the unrelated setter
        switch(setterName) {
            case "remoteHost":
                appender.setRemoteHost((String) value);
                break;
            case "queueSize":
                appender.setQueueSize((Integer) value);
                break;
            case "reconnectionDelay":
                // Duration from logback core util; using milliseconds constructor
                appender.setReconnectionDelay(new Duration(((Long) value)));
                break;
            default:
                fail("Unsupported setter name: " + setterName);
        }
        // when
        int actualPort = appender.getPort();
        // then
        assertEquals(expectedPort, actualPort, description);
    }

    /**
     * Validates that lifecycle operations (start/stop) do not modify the port.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("lifecycleProvider")
    void lifecycleOperationsDoNotAlterPort(Integer portToSet, boolean callStart, boolean callStop, int expectedPort, String description) {
        // given – optionally set the port before any lifecycle call
        if (portToSet != null) {
            appender.setPort(portToSet);
        }
        // when – invoke lifecycle methods as requested
        if (callStart) {
            appender.start();
        }
        if (callStop) {
            appender.stop();
        }
        // then
        int actualPort = appender.getPort();
        assertEquals(expectedPort, actualPort, description);
    }
}