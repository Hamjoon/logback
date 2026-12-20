package ch.qos.logback.core.net;

import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setPort_Test {

    private TestSyslogAppender appender;

    /**
     * Minimal concrete implementation of the abstract class.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // no‑op for this test
        }

        @Override
        public Layout<String> buildLayout() {
            // not needed for setPort testing
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // not needed for setPort testing
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // dummy implementation
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
        // Ensure the appender is in a clean state before each test.
        // The default port is defined in SyslogConstants.SYSLOG_PORT.
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started – safe even if start() was never called.
        appender.stop();
    }

    /**
     * Supplies the port values defined in the JSON test cases.
     *
     * @return a stream of {@link Arguments} each containing a single {@code int}
     *         representing the port to set.
     */
    private static Stream<Arguments> portValuesProvider() {
        return Stream.of(// Typical syslog port
        Arguments.of(514), // Edge case: zero
        Arguments.of(0), // Edge case: negative value (no validation performed)
        Arguments.of(-1), // Maximum valid TCP/UDP port number
        Arguments.of(65535), // Maximum Java int value
        Arguments.of(Integer.MAX_VALUE));
    }

    @Test
    void testSetPortChangesInternalState() {
        // Given – the default port (asserting the initial state is as expected)
        int defaultPort = SyslogConstants.SYSLOG_PORT;
        assertEquals(defaultPort, appender.getPort(), "Initial port should be the default Syslog port");
        // When – set a new port value
        int newPort = 5140;
        appender.setPort(newPort);
        // Then – the getter must reflect the new value
        assertEquals(newPort, appender.getPort(), "Port should be updated to the value supplied to setPort");
    }

    /**
     * Verify that, before any call to {@code setPort}, the appender reports the
     * default port defined in {@link SyslogConstants#SYSLOG_PORT}.
     */
    @Test
    void testDefaultPortIsSyslogConstant() {
        int expectedDefault = SyslogConstants.SYSLOG_PORT;
        assertEquals(expectedDefault, appender.getPort(), "Initial port should be the default Syslog port");
    }

    /**
     * Parameterized test that supplies a variety of port values (including edge
     * cases) to {@code setPort} and asserts that {@code getPort} returns the
     * exact value that was set.  The test data mirrors the JSON test cases
     * provided in the specification.
     */
    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() == {0}")
    @MethodSource("portValuesProvider")
    void testSetPortStoresProvidedValue(int portToSet) {
        // When – set the port to the supplied value
        appender.setPort(portToSet);
        // Then – the getter must reflect the same value
        assertEquals(portToSet, appender.getPort(), "Port should be updated to the value supplied to setPort");
    }
}