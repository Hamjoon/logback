package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getPort_Test {

    private SyslogAppenderBase<Object> appender;

    private SyslogOutputStream mockStream;

    /**
     * Concrete subclass used only for testing the abstract base class.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {

        private final SyslogOutputStream mockStream;

        TestAppender(SyslogOutputStream mockStream) {
            this.mockStream = mockStream;
        }

        @Override
        public Layout<Object> buildLayout() {
            // not needed for getPort()
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // The real implementation would create a network stream.
            // Here we simply return a mock to keep start()/stop() harmless.
            return mockStream;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // dummy implementation
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock and concrete appender before each test.
        mockStream = Mockito.mock(SyslogOutputStream.class);
        appender = new TestAppender(mockStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps GC in larger test suites.
        appender = null;
        mockStream = null;
    }

    private static Stream<Arguments> portAfterSetProvider() {
        return Stream.of(Arguments.of(514, 514), Arguments.of(0, 0), Arguments.of(-1, -1));
    }

    @Test
    void defaultPortShouldBeSyslogConstant() {
        // The default value is defined in SyslogAppenderBase as
        // SyslogConstants.SYSLOG_PORT (typically 514).
        assertEquals(SyslogConstants.SYSLOG_PORT, appender.getPort(), "Default port must match SyslogConstants.SYSLOG_PORT");
    }

    @Test
    void setPortShouldChangeReturnedValue() {
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort(), "Port after calling setPort must be the value that was set");
    }

    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() = {1}")
    @MethodSource("portAfterSetProvider")
    void portAfterSetShouldReturnSetValue(int setPort, int expected) {
        appender.setPort(setPort);
        assertEquals(expected, appender.getPort(), "Port after setPort should be the value that was set");
    }

    @Test
    void portAfterMultipleSets_LastCallWins() {
        appender.setPort(1514);
        appender.setPort(2514);
        assertEquals(2514, appender.getPort(), "The last setPort call should determine the returned value");
    }

    @Test
    void multipleSetSameValue_ShouldRemainUnchanged() {
        appender.setPort(1514);
        appender.setPort(1514);
        assertEquals(1514, appender.getPort(), "Setting the same value twice must keep that value");
    }

    @Test
    void maxPortBoundary_ShouldAcceptIntegerMaxValue() {
        appender.setPort(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, appender.getPort(), "Port should store Integer.MAX_VALUE without overflow");
    }

    @Test
    void minPortBoundary_ShouldAcceptIntegerMinValue() {
        appender.setPort(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, appender.getPort(), "Port should store Integer.MIN_VALUE without underflow");
    }

    @Test
    void portAfterStart_ShouldRemainUnchanged() {
        appender.setPort(1514);
        // start() should not modify the port
        appender.start();
        assertEquals(1514, appender.getPort(), "Port must stay the same after start()");
    }

    @Test
    void portAfterStop_ShouldRemainUnchanged() {
        appender.setPort(1514);
        appender.start();
        // stop() should not reset the port
        appender.stop();
        assertEquals(1514, appender.getPort(), "Port must stay the same after stop()");
    }

    @Test
    void setPortAfterStart_ShouldUpdatePort() {
        // start first
        appender.start();
        // then change the port
        appender.setPort(2514);
        assertEquals(2514, appender.getPort(), "Port must reflect new value after setPort called post‑start");
    }

    @Test
    void setPortAfterStop_ShouldUpdatePort() {
        appender.start();
        // lifecycle terminated
        appender.stop();
        // set a new port afterwards
        appender.setPort(3514);
        assertEquals(3514, appender.getPort(), "Port must reflect new value after setPort called post‑stop");
    }
}