package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSTARTTLS_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} used solely for testing
     * the {@code setSTARTTLS} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        // ---------------------------------------------------------------------
        // Boiler‑plate implementations of abstract members.
        // ---------------------------------------------------------------------
        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // No lifecycle semantics needed for this test.
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No buffering required for this test.
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Returning null is acceptable because the test never uses the result.
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Returning null is acceptable because the test never uses the result.
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No actual appending needed for this test.
        }

        // ---------------------------------------------------------------------
        // Optional overrides to keep the appender in a usable state.
        // ---------------------------------------------------------------------
        @Override
        public void start() {
            // The base class expects a Session; we provide a minimal stub.
            this.session = Session.getInstance(new java.util.Properties());
            super.start();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
    }

    @Test
    void setSTARTTLS_true_shouldEnableSTARTTLS() {
        // given
        assertFalse(appender.isSTARTTLS(), "STARTTLS should be disabled by default");
        // when
        appender.setSTARTTLS(true);
        // then
        assertTrue(appender.isSTARTTLS(), "STARTTLS should be enabled after setSTARTTLS(true)");
    }

    @Test
    void setSTARTTLS_false_shouldDisableSTARTTLS() {
        // given – first enable the flag to make the transition observable
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "Pre‑condition: STARTTLS must be enabled");
        // when
        appender.setSTARTTLS(false);
        // then
        assertFalse(appender.isSTARTTLS(), "STARTTLS should be disabled after setSTARTTLS(false)");
    }

    /**
     * Verify the default state of the STARTTLS flag.
     * The flag should be {@code false} before any call to {@code setSTARTTLS}.
     */
    @Test
    void default_STARTTLS_is_false() {
        // given – a freshly created appender (handled by @BeforeEach)
        // then
        assertFalse(appender.isSTARTTLS(), "STARTTLS should be disabled by default for a new SMTPAppenderBase instance");
    }
}