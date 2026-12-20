package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class AbstractSocketAppender_setPort_Test {

    /**
     * Concrete instance of the abstract class under test.
     */
    private AbstractSocketAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass that supplies the abstract methods.
        appender = new AbstractSocketAppender<Object>() {

            @Override
            protected PreSerializationTransformer<Object> getPST() {
                // The transformer must return a byte array; for the purposes of
                // these tests the actual content is irrelevant.
                return event -> new byte[0];
            }

            @Override
            protected void postProcessEvent(Object event) {
                // No post‑processing needed for the test.
            }
        };
        // The appender must be started before it can be used in some scenarios,
        // but for testing setPort/getPort it is not required.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to release any resources it might have allocated.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> provideBasicPortValues() {
        return Stream.of(// default constant
        Arguments.of(4560), // OS‑chosen port
        Arguments.of(0), // negative sentinel
        Arguments.of(-1), // max valid TCP port
        Arguments.of(65535), // Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE), // Integer.MIN_VALUE
        Arguments.of(Integer.MIN_VALUE), // arbitrary positive value
        Arguments.of(12345));
    }

    private static Stream<Arguments> provideAdditionalBoundaryPorts() {
        return Stream.of(// lowest positive non‑zero
        Arguments.of(1), // just above valid range
        Arguments.of(65536), // negative far from -1
        Arguments.of(-1000), // mid‑range positive
        Arguments.of(32767), // common HTTP port
        Arguments.of(8080));
    }

    private static Stream<Arguments> provideSequentialPortPairs() {
        return Stream.of(// idempotent case
        Arguments.of(1000, 2000), Arguments.of(3000, 3000));
    }

    @Test
    void setPort_assigns_given_value() {
        // given
        int expectedPort = 12345;
        // when
        appender.setPort(expectedPort);
        // then
        assertEquals(expectedPort, appender.getPort(), "The port set via setPort(int) should be returned by getPort()");
    }

    @Test
    void setPort_overwrites_previous_value() {
        // given
        int firstPort = 1111;
        int secondPort = 2222;
        appender.setPort(firstPort);
        assertEquals(firstPort, appender.getPort(), "Initial port should be set correctly");
        // when
        appender.setPort(secondPort);
        // then
        assertEquals(secondPort, appender.getPort(), "Subsequent call to setPort should overwrite the previous value");
    }

    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() = {0}")
    @MethodSource("provideBasicPortValues")
    void setPort_basicValues(int port) {
        appender.setPort(port);
        assertEquals(port, appender.getPort(), () -> "Expected getPort() to return the same value that was set: " + port);
    }

    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() = {0}")
    @MethodSource("provideAdditionalBoundaryPorts")
    void setPort_additionalBoundaryValues(int port) {
        appender.setPort(port);
        assertEquals(port, appender.getPort(), () -> "Boundary test failed for port value: " + port);
    }

    @ParameterizedTest(name = "[{index}] setPort({0}) then setPort({1}) → getPort() = {1}")
    @MethodSource("provideSequentialPortPairs")
    void setPort_sequentialUpdates(int firstPort, int secondPort) {
        appender.setPort(firstPort);
        assertEquals(firstPort, appender.getPort(), "First setPort value should be stored correctly");
        appender.setPort(secondPort);
        assertEquals(secondPort, appender.getPort(), "Second setPort should overwrite the first value");
    }

    @Test
    void setPort_does_not_modify_other_properties() {
        // Arrange – set other properties first
        appender.setRemoteHost("localhost");
        appender.setQueueSize(256);
        appender.setPort(4444);
        // Act & Assert
        assertAll(() -> assertEquals(4444, appender.getPort(), "Port should be 4444"), () -> assertEquals("localhost", appender.getRemoteHost(), "Remote host must stay unchanged"), () -> assertEquals(256, appender.getQueueSize(), "Queue size must stay unchanged"));
    }

    @Test
    void setPort_respects_ordering_with_remoteHost() {
        // Arrange – set remoteHost before port
        appender.setRemoteHost("example.com");
        appender.setPort(5555);
        // Act & Assert
        assertAll(() -> assertEquals(5555, appender.getPort(), "Port should be 5555 after setting"), () -> assertEquals("example.com", appender.getRemoteHost(), "Remote host should remain as set"));
    }

    @Test
    void setPort_after_start_is_allowed() {
        // Prepare a minimal configuration that does not trigger network activity.
        // Setting a remote host is optional for this test; we keep it null to avoid
        // any connection attempts inside start().
        assertDoesNotThrow(() -> appender.start(), "Calling start() should not throw for the minimal subclass");
        // Now change the port after the appender has been started.
        int newPort = 7000;
        assertDoesNotThrow(() -> appender.setPort(newPort), "setPort should be callable after start() without throwing");
        assertEquals(newPort, appender.getPort(), "Port must reflect the value set after start()");
    }

    @Test
    void setPort_after_stop_is_allowed() {
        // Start and then stop the appender to reach the stopped state.
        assertDoesNotThrow(() -> appender.start(), "Calling start() should not throw");
        assertDoesNotThrow(() -> appender.stop(), "Calling stop() should not throw");
        // Change the port after stop().
        int newPort = 9000;
        assertDoesNotThrow(() -> appender.setPort(newPort), "setPort should be callable after stop() without throwing");
        assertEquals(newPort, appender.getPort(), "Port must reflect the value set after stop()");
    }
}
