package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSTARTTLS_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the abstract base class.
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
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for test
        }

        /**
         * The real {@code start()} implementation checks a number of
         * configuration properties (SMTP host, from address, etc.).  For
         * the purpose of these unit tests we bypass those checks.
         */
        @Override
        public boolean checkEntryConditions() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // Disable background thread creation – it is not needed for flag tests.
        appender.setAsynchronousSending(false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid thread leaks
        // (the base class may start background threads when asynchronousSending is true).
        appender.stop();
    }

    private static Stream<Arguments> toggleSequences() {
        return Stream.of(// true → false → true  => true
        Arguments.of(new boolean[] { true, false, true }, true), // false → false        => false
        Arguments.of(new boolean[] { false, false }, false), // true → true          => true
        Arguments.of(new boolean[] { true, true }, true));
    }

    @Test
    void setSTARTTLS_true_setsFlag() {
        // given
        assertFalse(appender.isSTARTTLS(), "Pre‑condition: flag should start as false");
        // when
        appender.setSTARTTLS(true);
        // then
        assertTrue(appender.isSTARTTLS(), "STARTTLS flag should be true after setter call");
    }

    @Test
    void setSTARTTLS_false_setsFlag() {
        // given
        // ensure it starts as true
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "STARTTLS flag should be true before resetting to false");
        // when
        appender.setSTARTTLS(false);
        // then
        assertFalse(appender.isSTARTTLS(), "STARTTLS flag should be false after setter call");
    }

    @Test
    void defaultSTARTTLS_isFalse() {
        // Verify the default value before any setter call.
        assertFalse(appender.isSTARTTLS(), "Default STARTTLS flag should be false");
    }

    @ParameterizedTest(name = "[{index}] toggle sequence {0} → expected {1}")
    @MethodSource("toggleSequences")
    void multipleToggles_booleanSequence(boolean[] sequence, boolean expected) {
        // Apply each call in the provided sequence.
        for (boolean value : sequence) {
            appender.setSTARTTLS(value);
        }
        assertEquals(expected, appender.isSTARTTLS(), "Final STARTTLS value does not match expectation after sequence");
    }

    @Test
    void startRetainsPreviouslySetSTARTTLS() {
        // given
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "Pre‑condition: flag should be true before start");
        // when
        appender.start();
        // then
        assertTrue(appender.isSTARTTLS(), "STARTTLS flag should remain true after start()");
    }

    @Test
    void setAfterStartUpdatesFlag() {
        // given
        // start first
        appender.start();
        assertFalse(appender.isSTARTTLS(), "Pre‑condition: default flag is false");
        // when
        // explicit false (no change)
        appender.setSTARTTLS(false);
        assertFalse(appender.isSTARTTLS(), "Flag should still be false");
        // change to true
        appender.setSTARTTLS(true);
        // then
        assertTrue(appender.isSTARTTLS(), "STARTTLS flag should be true after setting it post‑start");
    }

    @Test
    void stopAllowsSubsequentModification() {
        // given
        appender.setSTARTTLS(true);
        appender.start();
        appender.stop();
        // when
        appender.setSTARTTLS(false);
        // then
        assertFalse(appender.isSTARTTLS(), "STARTTLS flag should be false after stop() and subsequent setSTARTTLS(false)");
    }

    @Test
    void starttlsAndSsl_areIndependent_trueFalse() {
        // given
        appender.setSTARTTLS(true);
        appender.setSSL(false);
        // then
        assertTrue(appender.isSTARTTLS(), "STARTTLS should be true after setSTARTTLS(true)");
        assertFalse(appender.isSSL(), "SSL should remain false after setSSL(false)");
    }

    @Test
    void starttlsAndSsl_areIndependent_falseTrue() {
        // given
        appender.setSTARTTLS(false);
        appender.setSSL(true);
        // then
        assertFalse(appender.isSTARTTLS(), "STARTTLS should be false after setSTARTTLS(false)");
        assertTrue(appender.isSSL(), "SSL should be true after setSSL(true)");
    }
}