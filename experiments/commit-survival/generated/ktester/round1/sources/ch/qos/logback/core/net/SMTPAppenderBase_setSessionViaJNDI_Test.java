package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSessionViaJNDI_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation used only for testing the setter/getter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for test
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
    void setSessionViaJNDI_true_setsFlagCorrectly() {
        // given
        boolean expected = true;
        // when
        appender.setSessionViaJNDI(expected);
        // then
        assertTrue(appender.isSessionViaJNDI(), "isSessionViaJNDI() should return true after setting true");
    }

    @Test
    void setSessionViaJNDI_false_setsFlagCorrectly() {
        // given
        boolean expected = false;
        // when
        appender.setSessionViaJNDI(expected);
        // then
        assertFalse(appender.isSessionViaJNDI(), "isSessionViaJNDI() should return false after setting false");
    }

    @Test
    void defaultSessionViaJNDI_isFalse() {
        // The default value of the flag is false (the field is a primitive boolean
        // that defaults to false). This test documents that expectation.
        assertFalse(appender.isSessionViaJNDI(), "Default value of sessionViaJNDI should be false");
    }
}