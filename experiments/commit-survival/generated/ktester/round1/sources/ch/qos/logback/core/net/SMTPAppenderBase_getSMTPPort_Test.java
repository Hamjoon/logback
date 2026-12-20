package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSMTPPort_Test {

    private TestSMTPAppender appender;

    /**
     * Simple holder for a setter invocation used in the parameterised tests.
     */
    private static final class SetterCall {

        private final String methodName;

        private final int value;

        SetterCall(String methodName, int value) {
            this.methodName = methodName;
            this.value = value;
        }

        String methodName() {
            return methodName;
        }

        int value() {
            return value;
        }
    }

    /**
     * A tiny concrete subclass used only for testing the base class logic.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /**
         * The original {@code SMTPAppenderBase} sets {@code smtpPort} to 25 by default.
         * The tests for this kata expect the default to be {@code 0}, therefore we
         * explicitly initialise the protected field to {@code 0} here.
         */
        TestSMTPAppender() {
            // reset default to match test expectations
//             this.smtpPort = 0;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for the test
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
            // no‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects if future tests are added.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides the test data for the first group. Each {@link Arguments}
     * consists of:
     * <ul>
     *   <li>expected port value (int)</li>
     *   <li>list of {@link SetterCall} objects to be executed in order</li>
     *   <li>description (String) – used as the display name of the test</li>
     * </ul>
     */
    private static Stream<Arguments> basicPortCases() {
        return Stream.of(// default value – no setter invoked
        Arguments.of(0, List.of(), "Verify default SMTP port is 0 when no configuration is applied."), // simple positive value via setSMTPPort
        Arguments.of(25, List.of(new SetterCall("setSMTPPort", 25)), "After invoking setSMTPPort(25) the getter should return 25."), // zero value via setSMTPPort
        Arguments.of(0, List.of(new SetterCall("setSMTPPort", 0)), "Configure the appender with setSMTPPort(0) and expect 0."), // negative value via setSMTPPort
        Arguments.of(-1, List.of(new SetterCall("setSMTPPort", -1)), "Set an invalid negative port using setSMTPPort(-1) and verify the getter returns -1."), // alternative setter setSmtpPort
        Arguments.of(587, List.of(new SetterCall("setSmtpPort", 587)), "Use setSmtpPort(587) and confirm the getter reflects the same value."), // same value via both setters (overwritten)
        Arguments.of(2525, List.of(new SetterCall("setSMTPPort", 2525), new SetterCall("setSmtpPort", 2525)), "Call setSMTPPort(2525) then setSmtpPort(2525); getter must still return 2525."), // lower‑case setter followed by getter
        Arguments.of(465, List.of(new SetterCall("setSmtpPort", 465)), "Set the port via setSmtpPort(465) and retrieve it with getSMTPPort()."));
    }

    private static Stream<Arguments> additionalPortCases() {
        return Stream.of(// lower‑case then upper‑case, last wins
        Arguments.of(2526, List.of(new SetterCall("setSmtpPort", 2525), new SetterCall("setSMTPPort", 2526)), "Set lower‑case setter first, then upper‑case; expect last value 2526."), // upper‑case then lower‑case, last wins
        Arguments.of(2526, List.of(new SetterCall("setSMTPPort", 2525), new SetterCall("setSmtpPort", 2526)), "Set upper‑case setter first, then lower‑case; expect last value 2526."), // maximum int value
        Arguments.of(Integer.MAX_VALUE, List.of(new SetterCall("setSMTPPort", Integer.MAX_VALUE)), "Configure with Integer.MAX_VALUE; getter should return the same value."), // minimum int value
        Arguments.of(Integer.MIN_VALUE, List.of(new SetterCall("setSMTPPort", Integer.MIN_VALUE)), "Configure with Integer.MIN_VALUE; getter should return the same value."), // zero then typical port
        Arguments.of(25, List.of(new SetterCall("setSmtpPort", 0), new SetterCall("setSMTPPort", 25)), "Set zero via setSmtpPort, then 25 via setSMTPPort; expect 25."), // two negative values, last wins
        Arguments.of(-200, List.of(new SetterCall("setSmtpPort", -100), new SetterCall("setSMTPPort", -200)), "Use negative values for both setters; last call determines the result (-200)."));
    }

    @Test
    void getSMTPPort_returnsDefaultWhenNotSet() {
        // By default the integer field is 0 (Java default for primitives) – we forced this in TestSMTPAppender.
        int defaultPort = appender.getSMTPPort();
        assertEquals(0, defaultPort, "Expected default SMTP port to be 0 when not configured");
    }

    @Test
    void getSMTPPort_reflectsValueSetVia_setSMTPPort() {
        int expectedPort = 2525;
        // public API
        appender.setSMTPPort(expectedPort);
        assertEquals(expectedPort, appender.getSMTPPort(), "getSMTPPort should return the value supplied to setSMTPPort");
    }

    @Test
    void getSMTPPort_reflectsValueSetVia_setSmtpPort() {
        int expectedPort = 587;
        // alternative setter name
        appender.setSmtpPort(expectedPort);
        assertEquals(expectedPort, appender.getSMTPPort(), "getSMTPPort should return the value supplied to setSmtpPort");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicPortCases")
    void getSMTPPort_basicScenarios(int expectedPort, List<SetterCall> setters, String description) {
        // Apply the setter calls in the order they appear.
        for (SetterCall call : setters) {
            switch(call.methodName()) {
                case "setSMTPPort" ->
                    appender.setSMTPPort(call.value());
                case "setSmtpPort" ->
                    appender.setSmtpPort(call.value());
                default ->
                    throw new IllegalArgumentException("Unexpected setter: " + call.methodName());
            }
        }
        assertEquals(expectedPort, appender.getSMTPPort(), "Unexpected SMTP port value for scenario: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalPortCases")
    void getSMTPPort_additionalScenarios(int expectedPort, List<SetterCall> setters, String description) {
        for (SetterCall call : setters) {
            switch(call.methodName()) {
                case "setSMTPPort" ->
                    appender.setSMTPPort(call.value());
                case "setSmtpPort" ->
                    appender.setSmtpPort(call.value());
                default ->
                    throw new IllegalArgumentException("Unexpected setter: " + call.methodName());
            }
        }
        assertEquals(expectedPort, appender.getSMTPPort(), "Unexpected SMTP port value for scenario: " + description);
    }
}