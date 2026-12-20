package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setPort_Test {

    private TestSyslogAppender appender;

    /**
     * Concrete implementation of the abstract {@link SyslogAppenderBase} used only for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public Layout<String> buildLayout() {
            // not needed for these tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // not needed for these tests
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
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects in other tests.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies a range of port values, covering normal, edge‑case and extreme integers.
     */
    private static Stream<Arguments> portProvider() {
        return Stream.of(// default syslog port
        Arguments.of(514), // zero – allowed because no validation
        Arguments.of(0), // negative value
        Arguments.of(-1), // maximum valid TCP/UDP port
        Arguments.of(65535), // beyond typical port range
        Arguments.of(123456), // extreme positive int
        Arguments.of(Integer.MAX_VALUE), // extreme negative int
        Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void defaultPortShouldBeSyslogConstant() {
        // The SyslogAppenderBase constructor initialises the port to SyslogConstants.SYSLOG_PORT.
        assertEquals(SyslogConstants.SYSLOG_PORT, appender.getPort(), "Default port must match SyslogConstants.SYSLOG_PORT");
    }

    @Test
    void setPortShouldUpdateInternalPort() {
        int newPort = 5140;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort(), "Port after calling setPort should be the value that was supplied");
    }

    /**
     * Parameterised test that exercises {@link SyslogAppenderBase#setPort(int)} with a variety of
     * values, including typical, boundary and extreme integers.
     *
     * <p>For each supplied port value we assert:
     * <ul>
     *   <li>the getter returns exactly the value passed to {@code setPort};</li>
     *   <li>all other configurable fields remain unchanged.</li>
     * </ul>
     *
     * @param port the value to set via {@code setPort}
     */
    @ParameterizedTest(name = "setPort({0}) stores the value without side‑effects")
    @MethodSource("portProvider")
    void setPortShouldStoreValueAndLeaveOtherFieldsUntouched(int port) {
        // Capture the state of all other fields before invoking setPort.
        String originalFacility = appender.getFacility();
        String originalSyslogHost = appender.getSyslogHost();
        String originalSuffixPattern = appender.getSuffixPattern();
        int originalMaxMessageSize = appender.getMaxMessageSize();
        Charset originalCharset = appender.getCharset();
        Layout<String> originalLayout = appender.getLayout();
        // Act: set the new port value.
        appender.setPort(port);
        // Assert: the port has been updated.
        assertEquals(port, appender.getPort(), "getPort() should return the value supplied to setPort()");
        // Assert: no other property has been modified.
        assertEquals(originalFacility, appender.getFacility(), "Facility string must remain unchanged");
        assertEquals(originalSyslogHost, appender.getSyslogHost(), "Syslog host must remain unchanged");
        assertEquals(originalSuffixPattern, appender.getSuffixPattern(), "Suffix pattern must remain unchanged");
        assertEquals(originalMaxMessageSize, appender.getMaxMessageSize(), "Max message size must remain unchanged");
        assertEquals(originalCharset, appender.getCharset(), "Charset must remain unchanged");
        assertEquals(originalLayout, appender.getLayout(), "Layout must remain unchanged");
    }
}