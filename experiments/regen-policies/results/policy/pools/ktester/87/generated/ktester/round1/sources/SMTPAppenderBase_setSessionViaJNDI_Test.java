package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSessionViaJNDI_Test {

    /**
     * Instance of a concrete subclass used for testing.
     */
    private SMTPAppenderBase<String> appender;

    /**
     * A very small concrete subclass of {@link SMTPAppenderBase}. All abstract
     * methods are implemented with no‑op or trivial behaviour because the
     * tests focus solely on the {@code setSessionViaJNDI} / {@code isSessionViaJNDI}
     * pair.
     *
     * @param <E> the type of logging event (String is sufficient for the test)
     */
    private static class TestSMTPAppenderBase<E> extends SMTPAppenderBase<E> {

        @Override
        protected boolean eventMarksEndOfLife(E eventObject) {
            // Not relevant for the current tests.
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<E> cb, StringBuffer sbuf) {
            // No‑op implementation.
        }

        @Override
        protected PatternLayoutBase<E> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout – not used in the tests.
            return null;
        }

        @Override
        protected Layout<E> makeSubjectLayout(String subjectStr) {
            // Return a dummy layout – not used in the tests.
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<E> cb, E eventObject) {
            // No‑op implementation.
        }

        // The following overrides are optional but make the lifecycle test safer.
        @Override
        public void start() {
            // Call the super implementation – it may perform checks,
            // but we have supplied minimal configuration in the test.
            super.start();
        }

        @Override
        public synchronized void stop() {
            // Call the super implementation to keep behaviour consistent.
            super.stop();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender before each test.
        appender = new TestSMTPAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no side‑effects leak between tests.
        appender = null;
    }

    @Test
    void setSessionViaJNDI_shouldEnableSessionViaJNDI_whenTruePassed() {
        // given
        boolean expected = true;
        // when
        appender.setSessionViaJNDI(expected);
        // then
        assertTrue(appender.isSessionViaJNDI(), "isSessionViaJNDI() should return true after setSessionViaJNDI(true)");
    }

    @Test
    void setSessionViaJNDI_shouldDisableSessionViaJNDI_whenFalsePassed() {
        // given
        boolean expected = false;
        // when
        appender.setSessionViaJNDI(expected);
        // then
        assertFalse(appender.isSessionViaJNDI(), "isSessionViaJNDI() should return false after setSessionViaJNDI(false)");
    }

    @Test
    void defaultSessionViaJNDI_isFalse_beforeAnySetterCall() {
        // given – a freshly created appender (setup in @BeforeEach)
        // when – we simply query the flag
        // then – the default must be false as documented
        assertFalse(appender.isSessionViaJNDI(), "Default value of sessionViaJNDI should be false");
    }

    @Test
    void setSessionViaJNDI_multipleToggles_lastCallWins() {
        // sequence: true → false → true
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI(), "After first call should be true");
        appender.setSessionViaJNDI(false);
        assertFalse(appender.isSessionViaJNDI(), "After second call should be false");
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI(), "Final value must reflect the last call (true)");
    }

    @Test
    void setSessionViaJNDI_idempotent_falseTwice() {
        // call false twice consecutively
        appender.setSessionViaJNDI(false);
        appender.setSessionViaJNDI(false);
        assertFalse(appender.isSessionViaJNDI(), "Calling setSessionViaJNDI(false) twice should still yield false");
    }

    @Test
    void setSessionViaJNDI_doesNotAffect_asynchronousSendingFlag() {
        // default value of asynchronousSending is true (see class field)
        boolean defaultAsync = appender.isAsynchronousSending();
        // set sessionViaJNDI to true
        appender.setSessionViaJNDI(true);
        // verify that asynchronousSending remains unchanged
        assertEquals(defaultAsync, appender.isAsynchronousSending(), "Changing sessionViaJNDI must not modify asynchronousSending flag");
    }

    @Test
    void setSessionViaJNDI_retainsValue_acrossStartAndStopLifecycle() {
        // configure minimal required properties so that start() does not fail
        appender.setSMTPHost("localhost");
        appender.setFrom("test@example.com");
        appender.setSubject("Test");
        // set the flag to true
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI(), "Pre‑condition: flag should be true");
        // invoke lifecycle methods
        appender.start();
        appender.stop();
        // after start/stop the flag must stay true
        assertTrue(appender.isSessionViaJNDI(), "isSessionViaJNDI() should remain true after start() and stop()");
    }
}