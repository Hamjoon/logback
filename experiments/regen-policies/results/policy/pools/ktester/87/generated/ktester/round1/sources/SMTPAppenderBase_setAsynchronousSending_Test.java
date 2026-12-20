package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setAsynchronousSending_Test {

    private SMTPAppenderBase<Object> appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}
     * required only to be able to instantiate the class under test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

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
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case start() was called
        // in future extensions of this test suite.
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> sameValueProvider() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    private static Stream<Arguments> asyncValuesProvider() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    @Test
    void setAsynchronousSending_true_updatesFlag() {
        // given
        assertTrue(appender.isAsynchronousSending(), "Default value of asynchronousSending should be true");
        // when
        appender.setAsynchronousSending(false);
        // then
        assertFalse(appender.isAsynchronousSending(), "asynchronousSending flag should be false after setting to false");
        // when
        appender.setAsynchronousSending(true);
        // then
        assertTrue(appender.isAsynchronousSending(), "asynchronousSending flag should be true after setting to true");
    }

    @Test
    void setAsynchronousSending_false_updatesFlag() {
        // given
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "Pre‑condition: flag should be true before setting to false");
        // when
        appender.setAsynchronousSending(false);
        // then
        assertFalse(appender.isAsynchronousSending(), "Flag should be false after invoking setAsynchronousSending(false)");
    }

    /**
     * Verify the default state of the flag on a newly constructed appender.
     */
    @Test
    void defaultState_isAsynchronousSending_true() {
        assertTrue(appender.isAsynchronousSending(), "A newly constructed SMTPAppenderBase should have asynchronousSending = true");
    }

    /**
     * Parameterized test that checks idempotence: setting the same value twice
     * must leave the flag unchanged.
     *
     * @param first  first value to set
     * @param second second value to set (same as first)
     */
    @ParameterizedTest(name = "Idempotence with value={0}")
    @MethodSource("sameValueProvider")
    void setAsynchronousSending_idempotent(boolean first, boolean second) {
        // first assignment
        appender.setAsynchronousSending(first);
        assertEquals(first, appender.isAsynchronousSending(), "Flag should match the first set value");
        // second assignment with the same value
        appender.setAsynchronousSending(second);
        assertEquals(second, appender.isAsynchronousSending(), "Flag should remain unchanged after setting the same value again");
    }

    /**
     * Toggle sequence: false → true.
     */
    @Test
    void toggleSequence_falseThenTrue() {
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "After first call with false, flag should be false");
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "After second call with true, flag should be true");
    }

    /**
     * Toggle sequence: true → false.
     */
    @Test
    void toggleSequence_trueThenFalse() {
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "After first call with true, flag should be true");
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "After second call with false, flag should be false");
    }

    /**
     * Ensure that changing {@code asynchronousSending} does not affect the
     * unrelated {@code SSL} and {@code STARTTLS} flags (both default to false).
     *
     * @param asyncValue value to set for asynchronousSending
     */
    @ParameterizedTest(name = "No side‑effect when async={0}")
    @MethodSource("asyncValuesProvider")
    void noSideEffect_onSslAndStartTls(boolean asyncValue) {
        // Pre‑condition check: defaults are false
        assertFalse(appender.isSSL(), "SSL should be false before any configuration");
        assertFalse(appender.isSTARTTLS(), "STARTTLS should be false before any configuration");
        // Change the asynchronous flag
        appender.setAsynchronousSending(asyncValue);
        // Verify that SSL and STARTTLS remain untouched
        assertFalse(appender.isSSL(), "Setting asynchronousSending must not change SSL flag");
        assertFalse(appender.isSTARTTLS(), "Setting asynchronousSending must not change STARTTLS flag");
    }
}