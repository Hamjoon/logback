package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

class SMTPAppenderBase_isSTARTTLS_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} for testing.
     */
    private static class TestAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op – not needed for the isSTARTTLS tests
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not used in these tests
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not used in these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op – not needed for the isSTARTTLS tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Provides the four basic scenarios described in the JSON under the
     * “isSTARTTLS behavior” group.
     */
    private static Stream<Arguments> behaviorScenarios() {
        return Stream.of(// default – no configuration changes
        Arguments.of((Consumer<TestAppender>) a -> {
        }, // no‑op
        false, "Default flag is false"), // enable once
        Arguments.of((Consumer<TestAppender>) a -> a.setSTARTTLS(true), true, "setSTARTTLS(true) → true"), // disable once (directly after construction)
        Arguments.of((Consumer<TestAppender>) a -> a.setSTARTTLS(false), false, "setSTARTTLS(false) → false"), // true then false – final state false
        Arguments.of((Consumer<TestAppender>) a -> {
            a.setSTARTTLS(true);
            a.setSTARTTLS(false);
        }, false, "setSTARTTLS(true) then setSTARTTLS(false) → false"));
    }

    /**
     * Provides the additional scenarios from the JSON under the
     * “isSTARTTLS additional scenarios” group.
     */
    private static Stream<Arguments> additionalScenarios() {
        return Stream.of(// idempotent true
        Arguments.of((Consumer<TestAppender>) a -> {
            a.setSTARTTLS(true);
            a.setSTARTTLS(true);
        }, true, "setSTARTTLS(true) twice → true"), // idempotent false
        Arguments.of((Consumer<TestAppender>) a -> {
            a.setSTARTTLS(false);
            a.setSTARTTLS(false);
        }, false, "setSTARTTLS(false) twice → false"), // alternating sequence ending with true
        Arguments.of((Consumer<TestAppender>) a -> {
            a.setSTARTTLS(true);
            a.setSTARTTLS(false);
            a.setSTARTTLS(true);
            a.setSTARTTLS(false);
            a.setSTARTTLS(true);
        }, true, "alternating toggles ending with true → true"), // unrelated configuration changes must not affect STARTTLS (default false)
        Arguments.of((Consumer<TestAppender>) a -> {
            a.setUsername("user");
            a.setPassword("secret");
            a.setSMTPHost("mail.example.com");
        }, false, "unrelated setters → flag stays false"), // set STARTTLS true and then change unrelated fields – flag stays true
        Arguments.of((Consumer<TestAppender>) a -> {
            a.setSTARTTLS(true);
            a.setUsername("user");
            a.setPassword("secret");
        }, true, "setSTARTTLS(true) then unrelated setters → true"));
    }

    @Test
    @DisplayName("Default STARTTLS flag should be false")
    void defaultIsSTARTTLS() {
        // given – a freshly created appender (setup in @BeforeEach)
        // when
        boolean result = appender.isSTARTTLS();
        // then
        assertFalse(result, "STARTTLS should be disabled by default");
    }

    @Test
    @DisplayName("Setting STARTTLS to true should be reflected by isSTARTTLS()")
    void setSTARTTLSTrue() {
        // given
        appender.setSTARTTLS(true);
        // when
        boolean result = appender.isSTARTTLS();
        // then
        assertTrue(result, "STARTTLS should be enabled after calling setSTARTTLS(true)");
    }

    @Test
    @DisplayName("Setting STARTTLS to false should be reflected by isSTARTTLS()")
    void setSTARTTLSFalse() {
        // given
        // first enable
        appender.setSTARTTLS(true);
        // then disable
        appender.setSTARTTLS(false);
        // when
        boolean result = appender.isSTARTTLS();
        // then
        assertFalse(result, "STARTTLS should be disabled after calling setSTARTTLS(false)");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("behaviorScenarios")
    @DisplayName("isSTARTTLS – basic behavior scenarios")
    void testIsSTARTTLSBehavior(Consumer<TestAppender> config, boolean expected, String description) {
        // Apply the sequence of configuration calls.
        config.accept(appender);
        // Verify the flag reflects the expected state.
        assertEquals(expected, appender.isSTARTTLS(), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalScenarios")
    @DisplayName("isSTARTTLS – additional edge‑case scenarios")
    void testIsSTARTTLSAdditionalScenarios(Consumer<TestAppender> config, boolean expected, String description) {
        // Apply the configuration sequence.
        config.accept(appender);
        // Assert the final STARTTLS state matches the expectation.
        assertEquals(expected, appender.isSTARTTLS(), description);
    }
}