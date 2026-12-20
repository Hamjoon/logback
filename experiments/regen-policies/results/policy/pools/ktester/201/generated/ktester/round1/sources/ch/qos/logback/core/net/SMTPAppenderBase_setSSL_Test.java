package ch.qos.logback.core.net;

import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

class SMTPAppenderBase_setSSL_Test {

    private TestSMTPAppender appender;

    /**
     * Simple concrete implementation of {@link SMTPAppenderBase} for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No‑op for test purposes
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for these tests
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No‑op for test purposes
        }

        @Override
        protected InternetAddress getAddress(String addressStr) {
            // not needed for these tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean up any background threads.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies test data for {@link #basicSslBehavior(String, boolean[], boolean)}.
     *
     * <p>Each {@code Arguments} entry corresponds to one case from the JSON
     * specification.</p>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> basicSslProvider() {
        return Stream.of(// 1. default false, explicitly set false
        org.junit.jupiter.params.provider.Arguments.of("Explicitly set false (no prior change)", new boolean[] { false }, false), // 2. set true
        org.junit.jupiter.params.provider.Arguments.of("Set true", new boolean[] { true }, true), // 3. true then false
        org.junit.jupiter.params.provider.Arguments.of("Set true then false (last call wins)", new boolean[] { true, false }, false), // 4. false then true
        org.junit.jupiter.params.provider.Arguments.of("Set false then true (last call wins)", new boolean[] { false, true }, true));
    }

    @Test
    void setSSL_toTrue_shouldMakeIsSSLReturnTrue() {
        // given
        assertFalse(appender.isSSL(), "SSL should be disabled by default");
        // when
        appender.setSSL(true);
        // then
        assertTrue(appender.isSSL(), "SSL flag should be true after calling setSSL(true)");
    }

    @Test
    void setSSL_toFalse_shouldMakeIsSSLReturnFalse() {
        // given
        // first enable it
        appender.setSSL(true);
        assertTrue(appender.isSSL(), "SSL should be true after enabling it");
        // when
        appender.setSSL(false);
        // then
        assertFalse(appender.isSSL(), "SSL flag should be false after calling setSSL(false)");
    }

    /**
     * Group: {@code SMTPAppenderBase#setSSL(boolean) – default value}
     *
     * <p>Validate that a newly instantiated {@link SMTPAppenderBase} reports SSL
     * disabled before any {@code setSSL} call.</p>
     */
    @Test
    void defaultSslFlag_isFalse() {
        // given – a fresh appender (created in @BeforeEach)
        // then
        assertFalse(appender.isSSL(), "SSL should be disabled by default for a newly created appender");
    }

    /**
     * Group: {@code SMTPAppenderBase#setSSL(boolean) – basic setter/getter behavior}
     *
     * <p>Runs several scenarios supplied by {@link #basicSslProvider()}. Each
     * scenario defines a sequence of {@code setSSL} invocations and the expected
     * final result of {@code isSSL()}.</p>
     *
     * @param description textual description of the scenario (used only for readability)
     * @param calls       an array of boolean values representing successive {@code setSSL} calls
     * @param expected    the expected value returned by {@code isSSL()} after the last call
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicSslProvider")
    void basicSslBehavior(String description, boolean[] calls, boolean expected) {
        // given – a fresh appender (already created)
        // when – apply the series of setSSL calls
        for (boolean value : calls) {
            appender.setSSL(value);
        }
        // then – the accessor must reflect the last call
        assertEquals(expected, appender.isSSL(), () -> "After calls " + java.util.Arrays.toString(calls) + " the SSL flag should be " + expected);
    }
}