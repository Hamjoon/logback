package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setPort_Test {

    /**
     * Concrete test appender used for exercising the base class.
     */
    private TestAppender appender;

    /**
     * Minimal concrete subclass of {@link SyslogAppenderBase}.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // not needed for setPort tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // not needed for setPort tests
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // dummy value
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in larger test suites.
        appender = null;
    }

    private static Stream<Arguments> provideSinglePortValues() {
        return Stream.of(// typical syslog port
        Arguments.of(514), // zero (allowed)
        Arguments.of(0), // negative value
        Arguments.of(-1), // Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE), // lowest positive port
        Arguments.of(1), // maximum unsigned‑short port
        Arguments.of(65535), // just beyond typical range
        Arguments.of(65536), // Integer.MIN_VALUE
        Arguments.of(Integer.MIN_VALUE), // large positive just below MAX_VALUE
        Arguments.of(Integer.MAX_VALUE - 1));
    }

    @Test
    void testSetPortChangesPortValue() {
        // GIVEN: a freshly created appender – its default port should be the
        // constant defined by SyslogConstants.SYSLOG_PORT.
        int defaultPort = SyslogConstants.SYSLOG_PORT;
        assertEquals(defaultPort, appender.getPort(), "Default port should match SyslogConstants.SYSLOG_PORT");
        // WHEN: we set a new port value.
        int newPort = 5140;
        appender.setPort(newPort);
        // THEN: the getter must reflect the new value.
        assertEquals(newPort, appender.getPort(), "Port should be updated to the value supplied to setPort()");
    }

    @Test
    void testSetPortAcceptsZeroAndNegativeValues() {
        // The base class does not validate the port value, so any int should be
        // accepted.  These edge cases are exercised to document the current
        // behaviour.
        // Zero
        appender.setPort(0);
        assertEquals(0, appender.getPort(), "Port should be set to zero");
        // Negative value
        int negativePort = -1;
        appender.setPort(negativePort);
        assertEquals(negativePort, appender.getPort(), "Port should be set to the negative value supplied");
    }

    @Test
    void testDefaultPort() {
        // The newly created appender should report the constant defined in
        // SyslogConstants.SYSLOG_PORT (normally 514).
        int expectedDefault = SyslogConstants.SYSLOG_PORT;
        assertEquals(expectedDefault, appender.getPort(), "Default port should match SyslogConstants.SYSLOG_PORT");
    }

    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() == {0}")
    @MethodSource("provideSinglePortValues")
    void testSetPortSingleValues(int port) {
        appender.setPort(port);
        assertEquals(port, appender.getPort(), () -> "Port should be set to the supplied value: " + port);
    }

    @Test
    void testSetPortMultipleCallsDifferentValues() {
        // first call
        appender.setPort(1514);
        // second call overwrites the first
        appender.setPort(514);
        assertEquals(514, appender.getPort(), "The last setPort call should overwrite previous values");
    }

    @Test
    void testSetPortMultipleCallsSameValue() {
        appender.setPort(514);
        // idempotent call
        appender.setPort(514);
        assertEquals(514, appender.getPort(), "Repeated calls with the same value must leave the stored value unchanged");
    }

    @Test
    void testSetPortAfterSyslogHost() {
        appender.setSyslogHost("example.com");
        appender.setPort(1514);
        assertAll(() -> assertEquals(1514, appender.getPort(), "Port should reflect the value set after syslogHost"), () -> assertEquals("example.com", appender.getSyslogHost(), "SyslogHost should retain the previously set value"));
    }

    @Test
    void testSetPortBeforeSyslogHost() {
        appender.setPort(1514);
        appender.setSyslogHost("example.com");
        assertAll(() -> assertEquals(1514, appender.getPort(), "Port should retain its value after syslogHost is changed"), () -> assertEquals("example.com", appender.getSyslogHost(), "SyslogHost should reflect the newly set value"));
    }
}