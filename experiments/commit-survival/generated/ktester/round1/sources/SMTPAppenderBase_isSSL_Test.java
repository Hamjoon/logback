package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import java.util.concurrent.Future;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_isSSL_Test {

    private SMTPAppenderBase<Object> appender;

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} used only for testing
     * the {@code isSSL()} accessor.
     *
     * @param <E> the type of the logging event
     */
    private static class TestSMTPAppender<E> extends SMTPAppenderBase<E> {

        @Override
        protected boolean eventMarksEndOfLife(E eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<E> cb, StringBuffer sbuf) {
            // no‑op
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
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean up any
        // background threads that might have been started by the parent class.
        if (appender != null) {
            appender.stop();
        }
    }

    static Stream<Arguments> toggleSequenceProvider() {
        return Stream.of(// true, false, true => final true
        Arguments.of("setSSL(true) → setSSL(false) → setSSL(true)", new boolean[] { true, false, true }, true), // false, true, false => final false
        Arguments.of("setSSL(false) → setSSL(true) → setSSL(false)", new boolean[] { false, true, false }, false));
    }

    static Stream<Arguments> idempotentProvider() {
        return Stream.of(// true, true => true
        Arguments.of("setSSL(true) twice", new boolean[] { true, true }, true), // false, false, false => false
        Arguments.of("setSSL(false) three times", new boolean[] { false, false, false }, false));
    }

    static Stream<Arguments> lifecycleProvider() {
        return Stream.of(Arguments.of("SSL true before lifecycle", true, true), Arguments.of("SSL false before lifecycle", false, false));
    }

    @Test
    void defaultSslIsFalse() {
        // By default the SSL flag should be false.
        assertFalse(appender.isSSL(), "SSL should be false when the appender is newly instantiated");
    }

    @Test
    void setSslTrueReturnsTrue() {
        // When SSL is enabled via the setter, isSSL() must reflect the change.
        appender.setSSL(true);
        assertTrue(appender.isSSL(), "SSL should be true after calling setSSL(true)");
    }

    @Test
    void setSslFalseAfterTrueReturnsFalse() {
        // Toggle the flag to true first, then back to false and verify.
        appender.setSSL(true);
        assertTrue(appender.isSSL(), "SSL should be true after setSSL(true)");
        appender.setSSL(false);
        assertFalse(appender.isSSL(), "SSL should be false after setSSL(false) following a true state");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("toggleSequenceProvider")
    void sslToggleSequence(String description, boolean[] steps, boolean expected) {
        // Apply each step in order: true -> setSSL(true), false -> setSSL(false)
        for (boolean step : steps) {
            appender.setSSL(step);
        }
        assertEquals(expected, appender.isSSL(), "After sequence " + java.util.Arrays.toString(steps) + " SSL should be " + expected);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("idempotentProvider")
    void sslIdempotentBehavior(String description, boolean[] steps, boolean expected) {
        for (boolean step : steps) {
            appender.setSSL(step);
        }
        assertEquals(expected, appender.isSSL(), "After idempotent steps " + java.util.Arrays.toString(steps) + " SSL should be " + expected);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("lifecycleProvider")
    void sslPersistsThroughLifecycle(String description, boolean initialValue, boolean expectedAfterLifecycle) {
        // Set the initial SSL flag.
        appender.setSSL(initialValue);
        assertEquals(initialValue, appender.isSSL(), "Pre‑condition failed: SSL should be " + initialValue + " before start/stop");
        // Invoke start() and stop() – these methods are defined in the parent class.
        appender.start();
        appender.stop();
        // Verify that the flag has not been altered by lifecycle calls.
        assertEquals(expectedAfterLifecycle, appender.isSSL(), "SSL flag should persist after start/stop");
    }
}