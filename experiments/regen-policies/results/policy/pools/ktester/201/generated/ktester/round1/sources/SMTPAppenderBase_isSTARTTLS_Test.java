package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_isSTARTTLS_Test {

    private TestSMTPAppender<String> appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}
     * required for instantiation in the tests.
     *
     * @param <E> the type of the logging event (String is sufficient for the tests)
     */
    private static class TestSMTPAppender<E> extends SMTPAppenderBase<E> {

        @Override
        protected boolean eventMarksEndOfLife(E eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<E> cb, StringBuffer sbuf) {
            // No‑op for test purposes
        }

        @Override
        protected PatternLayoutBase<E> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<E> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<E> cb, E eventObject) {
            // No‑op for test purposes
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        appender = new TestSMTPAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        appender = null;
    }

    @Test
    @DisplayName("Default STARTTLS flag should be false")
    void defaultStarttlsIsFalse() {
        // given – a freshly created appender (setup in @BeforeEach)
        // when
        boolean result = appender.isSTARTTLS();
        // then
        assertFalse(result, "STARTTLS should be disabled by default");
    }

    @Test
    @DisplayName("setSTARTTLS(true) enables STARTTLS")
    void setStarttlsTrueEnablesFlag() {
        // given
        appender.setSTARTTLS(true);
        // when
        boolean result = appender.isSTARTTLS();
        // then
        assertTrue(result, "STARTTLS should be enabled after setSTARTTLS(true)");
    }

    @Test
    @DisplayName("setSTARTTLS(false) disables STARTTLS")
    void setStarttlsFalseDisablesFlag() {
        // given – first enable, then disable
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "Pre‑condition: STARTTLS should be true after enabling");
        // when
        appender.setSTARTTLS(false);
        boolean result = appender.isSTARTTLS();
        // then
        assertFalse(result, "STARTTLS should be disabled after setSTARTTLS(false)");
    }
}