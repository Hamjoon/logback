package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSSL_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for testing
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
            // no‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender if it was started during a test.
        if (appender != null) {
            appender.stop();
            appender = null;
        }
    }

    /**
     * Provides sequences of {@code setSSL} calls together with the expected
     * final value of {@code isSSL()}. The description is used as the test name.
     */
    private static Stream<Arguments> sslSequences() {
        return Stream.of(// default state – no calls at all
        Arguments.of(List.of(), false, "Default value of SSL is false"), // single‑call cases
        Arguments.of(List.of(true), true, "After setSSL(true) → isSSL() should be true"), Arguments.of(List.of(false), false, "After setSSL(false) → isSSL() should be false"), // overwrite cases
        Arguments.of(List.of(true, false), false, "setSSL(true) then setSSL(false) → final isSSL() false"), // idempotence cases
        Arguments.of(List.of(false, false), false, "setSSL(false) twice → final isSSL() false"), Arguments.of(List.of(true, true), true, "setSSL(true) twice → final isSSL() true"), // toggle sequences
        Arguments.of(List.of(true, false, true), true, "toggle true → false → true → final isSSL() true"), Arguments.of(List.of(false, true, false), false, "toggle false → true → false → final isSSL() false"));
    }

    @Test
    void setSSL_toTrue_reflectedByIsSSL() {
        // given
        assertFalse(appender.isSSL(), "SSL should be false by default");
        // when
        appender.setSSL(true);
        // then
        assertTrue(appender.isSSL(), "SSL flag should be true after setSSL(true)");
    }

    @Test
    void setSSL_toFalse_reflectedByIsSSL() {
        // given
        // ensure we start from a true state
        appender.setSSL(true);
        assertTrue(appender.isSSL(), "Pre‑condition: SSL should be true");
        // when
        appender.setSSL(false);
        // then
        assertFalse(appender.isSSL(), "SSL flag should be false after setSSL(false)");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("sslSequences")
    void setSSL_sequence_reflectedByIsSSL(List<Boolean> sequence, boolean expected, String description) {
        // Ensure we start from the documented default (false)
        assertFalse(appender.isSSL(), "Pre‑condition: SSL should be false before any calls");
        // Apply the sequence of setSSL calls
        for (boolean value : sequence) {
            appender.setSSL(value);
        }
        // Verify the final state matches the expectation
        assertEquals(expected, appender.isSSL(), () -> "After sequence " + sequence + " -> " + description);
    }

    @Test
    void setSSL_doesNotAffectStartTLS() {
        // STARTTLS defaults to false
        assertFalse(appender.isSTARTTLS(), "Pre‑condition: STARTTLS should be false by default");
        // Enable SSL
        appender.setSSL(true);
        // SSL flag must be true
        assertTrue(appender.isSSL(), "SSL flag should be true after setSSL(true)");
        // STARTTLS must remain false
        assertFalse(appender.isSTARTTLS(), "STARTTLS flag must stay false after setSSL(true)");
    }
}