package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getPort_Test {

    private TestSocketAppender appender;

    /**
     * Simple concrete implementation of the abstract class for testing purposes.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        TestSocketAppender() {
            // The real AbstractSocketAppender has a constructor that expects a QueueFactory
            // and an ObjectWriterFactory. Those classes are part of Logback core, so we just
            // forward dummy instances (the actual behaviour of those factories is irrelevant
            // for the getPort() tests).
            super(new QueueFactory(), new ObjectWriterFactory());
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // No transformation needed for the test
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started during a test (not required here).
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> provideSinglePortValues() {
        return Stream.of(Arguments.of(1234, 1234), Arguments.of(0, 0), Arguments.of(-1, -1), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    private static Stream<Arguments> provideMultiplePortSequences() {
        return Stream.of(Arguments.of(new int[] { 1234, 4321 }, 4321), Arguments.of(new int[] { -100, 0 }, 0));
    }

    private static Stream<Arguments> provideExtremePortValues() {
        return Stream.of(Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE), Arguments.of(65535, 65535), Arguments.of(65536, 65536));
    }

    @Test
    void getPort_returnsDefaultPort_whenAppenderIsCreated() {
        // Given – a newly created appender (handled in @BeforeEach)
        // When
        int port = appender.getPort();
        // Then
        assertEquals(AbstractSocketAppender.DEFAULT_PORT, port, "The default port should be the constant DEFAULT_PORT");
    }

    @Test
    void getPort_reflectsValueSetViaSetPort() {
        // Given
        int newPort = 12345;
        appender.setPort(newPort);
        // When
        int port = appender.getPort();
        // Then
        assertEquals(newPort, port, "getPort() should return the value previously set via setPort()");
    }

    @ParameterizedTest(name = "[{index}] setPort({0}) → expected {1}")
    @MethodSource("provideSinglePortValues")
    void getPort_reflectsCustomPortValues(int portToSet, int expected) {
        appender.setPort(portToSet);
        assertEquals(expected, appender.getPort(), "After setPort(" + portToSet + ") getPort() must return " + expected);
    }

    @ParameterizedTest(name = "[{index}] setPort sequence {0} → expected {1}")
    @MethodSource("provideMultiplePortSequences")
    void getPort_reflectsLastPortAfterMultipleSetPortCalls(int[] portsToSet, int expected) {
        for (int p : portsToSet) {
            appender.setPort(p);
        }
        assertEquals(expected, appender.getPort(), "After the sequence " + java.util.Arrays.toString(portsToSet) + " the getter must return the last value " + expected);
    }

    @ParameterizedTest(name = "[{index}] setPort({0}) → expected {1}")
    @MethodSource("provideExtremePortValues")
    void getPort_handlesExtremeIntegerValues(int portToSet, int expected) {
        appender.setPort(portToSet);
        assertEquals(expected, appender.getPort(), "Port value " + portToSet + " should be stored unchanged");
    }

    @Test
    void getPort_persistsAfterStartAndStop_whenPortWasSet() {
        int customPort = 8080;
        appender.setPort(customPort);
        // start may perform internal initialisation
        appender.start();
        // stop should not reset the port
        appender.stop();
        assertEquals(customPort, appender.getPort(), "Port must remain unchanged after start() and stop()");
    }

    @Test
    void getPort_staysAtDefaultAfterLifecycleWhenNoPortSet() {
        // No explicit setPort – we just go through the lifecycle
        appender.start();
        appender.stop();
        assertEquals(AbstractSocketAppender.DEFAULT_PORT, appender.getPort(), "Default port must stay unchanged after start() and stop()");
    }

    @Test
    void getPort_unchangedWhenSettingSameValueRepeatedly() {
        int repeatedPort = 1234;
        appender.setPort(repeatedPort);
        // second call with the same value
        appender.setPort(repeatedPort);
        assertEquals(repeatedPort, appender.getPort(), "Setting the same port value twice should leave the getter unchanged");
    }
}