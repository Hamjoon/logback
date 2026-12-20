package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setPort_Test {

    private TestSocketAppender appender;

    /**
     * Simple concrete subclass used only for testing the {@code setPort} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        TestSocketAppender() {
            // use the protected no‑arg constructor which delegates to the
            // (QueueFactory, ObjectWriterFactory) constructor.
            super();
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for this test
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the concrete test appender before each test.
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid thread leakage
        // in case a subclass implementation starts background threads in the future.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// typical positive port
        Arguments.of(1234), // lowest non‑negative value
        Arguments.of(0), // max int value
        Arguments.of(Integer.MAX_VALUE), // negative value (no validation)
        Arguments.of(-1));
    }

    private static Stream<Arguments> overwriteBehaviorProvider() {
        return Stream.of(Arguments.of(1111, 2222));
    }

    private static Stream<Arguments> extremeValuesProvider() {
        return Stream.of(// -2147483648
        Arguments.of(Integer.MIN_VALUE), // highest valid TCP/UDP port
        Arguments.of(65535), // just beyond the valid range
        Arguments.of(65536));
    }

    private static Stream<Arguments> idempotentProvider() {
        return Stream.of(Arguments.of(5000, 5000));
    }

    private static Stream<Arguments> wellKnownPortsProvider() {
        return Stream.of(// HTTP
        Arguments.of(80), // HTTPS
        Arguments.of(443));
    }

    @Test
    void setPort_ShouldUpdatePortField() {
        // given
        int expectedPort = 12345;
        // when
        appender.setPort(expectedPort);
        // then
        assertEquals(expectedPort, appender.getPort(), "The port set via setPort(int) should be returned by getPort()");
    }

    /* -------------------------------------------------------------
     *  Test group: setPort basic functionality
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() == {0}")
    @MethodSource("basicFunctionalityProvider")
    void setPort_BasicFunctionality(int port) {
        // when
        appender.setPort(port);
        // then
        assertEquals(port, appender.getPort(), "The port set via setPort(int) should be returned by getPort()");
    }

    /* -------------------------------------------------------------
     *  Test group: setPort overwrite behavior
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setPort({0}) then setPort({1}) → getPort() == {1}")
    @MethodSource("overwriteBehaviorProvider")
    void setPort_OverwriteBehavior(int firstPort, int secondPort) {
        // first call
        appender.setPort(firstPort);
        // second call should overwrite the first
        appender.setPort(secondPort);
        assertEquals(secondPort, appender.getPort(), "The second setPort call should overwrite the first value");
    }

    /* -------------------------------------------------------------
     *  Test group: setPort extreme integer values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() == {0}")
    @MethodSource("extremeValuesProvider")
    void setPort_ExtremeIntegerValues(int port) {
        appender.setPort(port);
        assertEquals(port, appender.getPort(), "Extreme integer values should be stored unchanged");
    }

    /* -------------------------------------------------------------
     *  Test group: setPort idempotent behavior
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setPort({0}) twice → getPort() == {0}")
    @MethodSource("idempotentProvider")
    void setPort_IdempotentBehavior(int firstPort, int secondPort) {
        appender.setPort(firstPort);
        // same value as firstPort
        appender.setPort(secondPort);
        assertEquals(firstPort, appender.getPort(), "Repeated setPort with the same value should leave the stored value unchanged");
    }

    /* -------------------------------------------------------------
     *  Test group: setPort multiple overwrites
     * ------------------------------------------------------------- */
    @Test
    void setPort_MultipleOverwrites() {
        // first overwrite
        appender.setPort(1111);
        // second overwrite
        appender.setPort(2222);
        // third overwrite – this is the value we expect to be stored
        appender.setPort(3333);
        assertEquals(3333, appender.getPort(), "The last call to setPort should overwrite all previous values");
    }

    /* -------------------------------------------------------------
     *  Test group: setPort typical well‑known ports
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() == {0}")
    @MethodSource("wellKnownPortsProvider")
    void setPort_TypicalWellKnownPorts(int port) {
        appender.setPort(port);
        assertEquals(port, appender.getPort(), "Well‑known ports should be stored without modification");
    }

    /* -------------------------------------------------------------
     *  Test group: setPort large positive value beyond typical range
     * ------------------------------------------------------------- */
    @Test
    void setPort_LargePositiveValueBeyondTypicalRange() {
        int largePort = 1_000_000;
        appender.setPort(largePort);
        assertEquals(largePort, appender.getPort(), "A large positive integer beyond normal port ranges should be stored unchanged");
    }
}