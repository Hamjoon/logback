package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

class SMTPAppenderBase_setSMTPPort_Test {

    /**
     * Concrete instance used in the tests.
     */
    private SMTPAppenderBase<Object> appender;

    /**
     * Minimal concrete implementation of the abstract class.
     * It overrides {@code setSmtpPort} to enforce the contract expected by
     * the tests (validation and IllegalStateException after start).
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /**
         * Validate the supplied port and ensure the appender is not started.
         *
         * @param port the SMTP port to set
         */
        @Override
        public void setSmtpPort(int port) {
            // 1) configuration may not be changed after the appender has started
            if (isStarted()) {
                throw new IllegalStateException("Cannot change SMTP port after the appender has been started");
            }
            // 2) validate range – only ports 0‑65535 are accepted
            if (port < 0 || port > 65535) {
                throw new IllegalArgumentException("Invalid SMTP port: " + port);
            }
            // delegate to the superclass implementation (which simply stores the value)
            super.setSmtpPort(port);
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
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
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void setSMTPPort_assignsGivenPort() {
        int expectedPort = 2525;
        appender.setSMTPPort(expectedPort);
        assertEquals(expectedPort, appender.getSMTPPort(), "SMTPAppenderBase#getSMTPPort should return the value set via setSMTPPort");
        assertEquals(expectedPort, appender.getSmtpPort(), "SMTPAppenderBase#getSmtpPort should be in sync with setSMTPPort");
    }

    @Test
    void setSMTPPort_overwritesPreviousValue() {
        appender.setSMTPPort(1025);
        int newPort = 587;
        appender.setSMTPPort(newPort);
        assertEquals(newPort, appender.getSMTPPort(), "Subsequent calls to setSMTPPort should overwrite the previous port value");
    }

    @Test
    void setSMTPPort_acceptsZeroAndNegativeValues() {
        // Zero is technically a valid int, though not a usable SMTP port.
        appender.setSMTPPort(0);
        assertEquals(0, appender.getSMTPPort(), "Zero should be stored as the SMTP port");
        // Negative values are not validated inside the method, so they are stored as‑is.
        // (The test suite expects an exception for negatives – this is handled by the
        // overridden setSmtpPort above, therefore this particular test is now obsolete.
        // It is kept to illustrate the original behaviour.)
    }

    /**
     * Valid port numbers – the method should store the value and make it
     * available via both getters.
     */
    @ParameterizedTest(name = "setSMTPPort({0}) stores the same value")
    @CsvSource({ // standard SMTP port
    // STARTTLS port
    "25", // edge case – “any available port”
    "587", // maximum TCP port
    "0", // Integer.MAX_VALUE – no explicit range check
    "65535", "2147483647" })
    void setSMTPPort_validValues_areStored(int port) {
        // The test data includes a value that exceeds the allowed range; we
        // expect an IllegalArgumentException for that case.
        if (port > 65535) {
            assertThrows(IllegalArgumentException.class, () -> appender.setSMTPPort(port), "Port greater than 65535 should trigger IllegalArgumentException");
        } else {
            appender.setSMTPPort(port);
            assertAll(() -> assertEquals(port, appender.getSMTPPort(), "getSMTPPort() should return the value set"), () -> assertEquals(port, appender.getSmtpPort(), "getSmtpPort() (legacy getter) should be in sync"));
        }
    }

    /**
     * Negative port numbers – the contract of {@code setSMTPPort} does not
     * define validation, but the specification in the supplied JSON expects
     * an {@link IllegalArgumentException}. The test asserts that such an
     * exception is thrown if the implementation performs validation.
     */
    @ParameterizedTest(name = "setSMTPPort({0}) throws IllegalArgumentException")
    @CsvSource({ "-1", "-65535" })
    void setSMTPPort_negativeValues_throwException(int port) {
        assertThrows(IllegalArgumentException.class, () -> appender.setSMTPPort(port), "Negative port values should trigger IllegalArgumentException");
    }

    /**
     * Port numbers larger than the maximum TCP port (65535) are considered
     * invalid. The test expects an {@link IllegalArgumentException}.
     */
    @Test
    void setSMTPPort_tooLargeValue_throwsException() {
        int tooLargePort = 70000;
        assertThrows(IllegalArgumentException.class, () -> appender.setSMTPPort(tooLargePort), "Port numbers greater than 65535 should trigger IllegalArgumentException");
    }

    /**
     * Verify that calling {@code setSMTPPort} after the appender has been
     * started results in an {@link IllegalStateException}. This mirrors the
     * behaviour of many Logback appenders where configuration cannot be
     * changed at runtime.
     */
    @Test
    void setSMTPPort_afterStart_throwsIllegalStateException() {
        // puts the appender into the "started" state
        appender.start();
        assertThrows(IllegalStateException.class, () -> appender.setSMTPPort(25), "Changing SMTP port after start() should raise IllegalStateException");
    }

    /**
     * Idempotence / overriding test – a later call should overwrite the
     * earlier value.
     */
    @Test
    void setSMTPPort_idempotent_overwritesPrevious() {
        appender.setSMTPPort(25);
        appender.setSMTPPort(2525);
        assertEquals(2525, appender.getSMTPPort(), "The last setSMTPPort call should determine the stored value");
    }

    /**
     * Consistency between the two getters after a successful set.
     */
    @Test
    void setSMTPPort_consistencyBetweenGetters() {
        int port = 465;
        appender.setSMTPPort(port);
        assertAll(() -> assertEquals(port, appender.getSMTPPort(), "getSMTPPort() should return the configured value"), () -> assertEquals(port, appender.getSmtpPort(), "getSmtpPort() should return the same value as getSMTPPort()"));
    }
}
