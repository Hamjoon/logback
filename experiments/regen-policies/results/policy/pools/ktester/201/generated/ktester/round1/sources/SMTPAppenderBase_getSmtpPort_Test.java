package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSmtpPort_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation used only for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for testing
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case start() was called in future tests.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<Arguments> provideSetSmtpPortValues() {
        return Stream.of(// typical custom port
        Arguments.of(587, 587), // edge case: zero
        Arguments.of(0, 0), // edge case: negative
        Arguments.of(-1, -1), // max int
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    private static Stream<Arguments> provideSetSMTPPortValues() {
        return Stream.of(// typical custom port
        Arguments.of(2525, 2525), // zero
        Arguments.of(0, 0), // negative
        Arguments.of(-42, -42), // max int
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("Default SMTP port should be 25")
    void defaultSmtpPort_isTwentyFive() {
        // When the appender is newly created, the smtpPort field should retain its default.
        int port = appender.getSmtpPort();
        assertEquals(25, port, "The default SMTP port must be 25");
    }

    @Test
    @DisplayName("Setting SMTP port updates the value returned by getSmtpPort()")
    void setSmtpPort_updatesPort() {
        // Given: a custom port value
        int customPort = 587;
        appender.setSmtpPort(customPort);
        // When: retrieving the port via the getter
        int retrievedPort = appender.getSmtpPort();
        // Then: the retrieved value must match the one that was set.
        assertEquals(customPort, retrievedPort, "getSmtpPort() should return the value previously set via setSmtpPort()");
    }

    @ParameterizedTest(name = "[{index}] setSMTPPort({0}) → expected {1}")
    @MethodSource("provideSetSMTPPortValues")
    @DisplayName("setSMTPPort updates the same internal smtpPort field")
    void setSMTPPort_updatesPort(int inputPort, int expectedPort) {
        appender.setSMTPPort(inputPort);
        int retrievedPort = appender.getSmtpPort();
        assertEquals(expectedPort, retrievedPort, () -> "getSmtpPort() should return the value set via setSMTPPort(" + inputPort + ")");
    }

    @Test
    @DisplayName("setSmtpPort followed by setSMTPPort – last call wins")
    void multipleSetters_lastOneWins() {
        // first call
        appender.setSmtpPort(25);
        // second call should overwrite
        appender.setSMTPPort(465);
        assertEquals(465, appender.getSmtpPort(), "The last setter invocation (setSMTPPort) must determine the final port value");
    }

    @Test
    @DisplayName("Calling setSmtpPort(2525) twice leaves the value unchanged")
    void repeatedSameSetter_callsLeaveValueUnchanged() {
        appender.setSmtpPort(2525);
        // same value again
        appender.setSmtpPort(2525);
        assertEquals(2525, appender.getSmtpPort(), "Repeated calls with the same value should not alter the stored port");
    }

    @Test
    @DisplayName("setSMTPPort then setSmtpPort – last call wins")
    void mixedSetterOrder_lastCallWins() {
        appender.setSMTPPort(2525);
        appender.setSmtpPort(587);
        assertEquals(587, appender.getSmtpPort(), "When setSMTPPort is called before setSmtpPort, the latter should win");
    }

    @Test
    @DisplayName("Resetting to default port after a custom value works")
    void resetToDefaultAfterCustomPort() {
        // custom value
        appender.setSmtpPort(587);
        // reset to default
        appender.setSmtpPort(25);
        assertEquals(25, appender.getSmtpPort(), "After resetting to the default (25), getSmtpPort() must return 25");
    }

    @Test
    @DisplayName("setSMTPPort then setSmtpPort with identical values")
    void identicalValuesViaBothSetters() {
        appender.setSMTPPort(2525);
        appender.setSmtpPort(2525);
        assertEquals(2525, appender.getSmtpPort(), "Identical values set via both setters should result in that value");
    }
}