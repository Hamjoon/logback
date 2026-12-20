package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSmtpHost_Test {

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
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the pattern clear
        appender = null;
    }

    private static Stream<Arguments> basicGetterBehaviourProvider() {
        return Stream.of(// default state – no setter invoked
        Arguments.of("none", null, "Default value when never set", null), // setSmtpHost with a normal host
        Arguments.of("setSmtpHost", "mail.example.com", "After setSmtpHost(\"mail.example.com\")", "mail.example.com"), // setSMTPHost with a normal host
        Arguments.of("setSMTPHost", "smtp.backup.org", "After setSMTPHost(\"smtp.backup.org\")", "smtp.backup.org"), // empty string via setSmtpHost
        Arguments.of("setSmtpHost", "", "Empty string should be returned unchanged", ""), // whitespace‑only string via setSMTPHost
        Arguments.of("setSMTPHost", "  \t\n", "Whitespace‑only string should be preserved", "  \t\n"), // host with colon and port via setSmtpHost
        Arguments.of("setSmtpHost", "mail.example.com:587", "Host with colon/port is returned unchanged", "mail.example.com:587"), // multiple hosts separated by semicolon via setSmtpHost
        Arguments.of("setSmtpHost", "mail.example.com;mail.backup.org", "Multiple hosts string is returned unchanged", "mail.example.com;mail.backup.org"));
    }

    private void invokeSetter(String setter, String value) {
        switch(setter) {
            case "setSmtpHost":
                appender.setSmtpHost(value);
                break;
            case "setSMTPHost":
                appender.setSMTPHost(value);
                break;
            default:
                fail("Unsupported setter: " + setter);
        }
    }

    private static Stream<Arguments> nullHandlingAndPrecedenceProvider() {
        return Stream.of(// setSmtpHost(null) -> null
        Arguments.of("setSmtpHost", null, "none", null, "Calling setSmtpHost(null) should store null", null), // set non‑null then setSmtpHost(null) -> null
        Arguments.of("setSmtpHost", "initial.example.com", "setSmtpHost", null, "Overwrite previous non‑null with null via setSmtpHost", null), // setSmtpHost then setSMTPHost -> last wins
        Arguments.of("setSmtpHost", "primary.example.com", "setSMTPHost", "secondary.example.com", "setSMTPHost should override previous setSmtpHost", "secondary.example.com"), // setSMTPHost then setSmtpHost -> last wins
        Arguments.of("setSMTPHost", "initial.example.org", "setSmtpHost", "override.example.org", "setSmtpHost should override previous setSMTPHost", "override.example.org"), // whitespace with leading/trailing spaces via setSmtpHost
        Arguments.of("setSmtpHost", "  host.with.spaces.com  ", "none", null, "Preserve leading/trailing whitespace", "  host.with.spaces.com  "));
    }

    @Test
    void getSmtpHost_ReturnsNull_WhenNotSet() {
        // By default the smtpHost field is null
        assertNull(appender.getSmtpHost(), "Expected smtpHost to be null before any setter is invoked");
    }

    @Test
    void getSmtpHost_ReturnsValue_AfterSetSmtpHost() {
        String expectedHost = "smtp.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals(expectedHost, appender.getSmtpHost(), "getSmtpHost should return the value supplied via setSmtpHost");
    }

    @Test
    void getSmtpHost_ReturnsValue_AfterSetSMTPHost() {
        // The class also exposes setSMTPHost as a public setter; it should behave identically
        String expectedHost = "mail.server.org";
        appender.setSMTPHost(expectedHost);
        assertEquals(expectedHost, appender.getSmtpHost(), "getSmtpHost should return the value supplied via setSMTPHost");
    }

    /**
     * Covers the first group of test cases:
     * - default value (null)
     * - values set via {@code setSmtpHost}
     * - values set via {@code setSMTPHost}
     * - empty string, whitespace, colon/port, multiple hosts
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicGetterBehaviourProvider")
    void getSmtpHost_BasicBehaviour(String setterMethod, String valueToSet, String description, String expected) {
        // Apply the appropriate setter based on the test case
        if ("setSmtpHost".equals(setterMethod)) {
            appender.setSmtpHost(valueToSet);
        } else if ("setSMTPHost".equals(setterMethod)) {
            appender.setSMTPHost(valueToSet);
        } else {
            fail("Unsupported setter method: " + setterMethod);
        }
        // Verify the getter returns the expected result (null or exact string)
        if (expected == null) {
            assertNull(appender.getSmtpHost(), "Expected null for getter after " + setterMethod + " with value: " + valueToSet);
        } else {
            assertEquals(expected, appender.getSmtpHost(), "Getter returned unexpected value after " + setterMethod);
        }
    }

    /**
     * Covers the second group of test cases that focus on null handling and
     * the precedence when both setters are used.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nullHandlingAndPrecedenceProvider")
    void getSmtpHost_NullHandlingAndPrecedence(String firstSetter, String firstValue, String secondSetter, String secondValue, String description, String expected) {
        // Apply first setter if it is not "none"
        if (!"none".equals(firstSetter)) {
            invokeSetter(firstSetter, firstValue);
        }
        // Apply second setter if it is not "none"
        if (!"none".equals(secondSetter)) {
            invokeSetter(secondSetter, secondValue);
        }
        // Verify the final value
        if (expected == null) {
            assertNull(appender.getSmtpHost(), "Expected null after setters: " + firstSetter + "(" + firstValue + "), " + secondSetter + "(" + secondValue + ")");
        } else {
            assertEquals(expected, appender.getSmtpHost(), "Unexpected value after setters: " + firstSetter + "(" + firstValue + "), " + secondSetter + "(" + secondValue + ")");
        }
    }
}