package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;

class SMTPAppenderBase_getSmtpHost_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for the current tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for the current tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for this test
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

    private static Stream<Arguments> provideHostAssignments() {
        return Stream.of(// regular non‑null values
        Arguments.of("setSmtpHost", "mail.example.com", "mail.example.com"), Arguments.of("setSMTPHost", "smtp2.example.com", "smtp2.example.com"), // explicit null assignment
        Arguments.of("setSmtpHost", null, null), // empty string – no trimming/validation performed
        Arguments.of("setSmtpHost", "", ""));
    }

    @Test
    void getSmtpHost_ShouldReturnNull_WhenNeverSet() {
        assertNull(appender.getSmtpHost(), "Expected getSmtpHost() to return null when the host has not been configured.");
    }

    @Test
    void getSmtpHost_ShouldReturnValue_SetViaSetSmtpHost() {
        String expected = "smtp.example.com";
        appender.setSmtpHost(expected);
        assertEquals(expected, appender.getSmtpHost(), "getSmtpHost() should return the value previously set via setSmtpHost().");
    }

    @Test
    void getSmtpHost_ShouldReturnValue_SetViaSetSMTPHost() {
        String expected = "smtp2.example.com";
        appender.setSMTPHost(expected);
        assertEquals(expected, appender.getSmtpHost(), "getSmtpHost() should return the value previously set via setSMTPHost().");
    }

    @Test
    void getSmtpHost_ShouldReflectLatestAssignment_WhenBothSettersAreUsed() {
        // first assignment via setSmtpHost
        appender.setSmtpHost("first.host.com");
        assertEquals("first.host.com", appender.getSmtpHost(), "Initial setSmtpHost value not reflected.");
        // second assignment via setSmtpHost (overwrite)
        appender.setSmtpHost("second.host.com");
        assertEquals("second.host.com", appender.getSmtpHost(), "Subsequent setSmtpHost should overwrite previous value.");
    }

    /**
     * Parameterized test covering the three basic ways of assigning a host:
     * <ul>
     *   <li>setSmtpHost(String)</li>
     *   <li>setSMTPHost(String) – alias</li>
     *   <li>setSmtpHost(null) and setSmtpHost("") – edge values</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => setter={0}, value={1}, expected={2}")
    @MethodSource("provideHostAssignments")
    void getSmtpHost_ShouldReturnValue_AfterSetting(String setterMethod, String valueToSet, String expected) throws Exception {
        // Use reflection to invoke the appropriate setter without duplicating code.
        if ("setSmtpHost".equals(setterMethod)) {
            appender.setSmtpHost(valueToSet);
        } else if ("setSMTPHost".equals(setterMethod)) {
            appender.setSMTPHost(valueToSet);
        } else {
            fail("Unsupported setter method: " + setterMethod);
        }
        assertEquals(expected, appender.getSmtpHost(), String.format("After calling %s(\"%s\"), getSmtpHost() should return \"%s\".", setterMethod, valueToSet, expected));
    }

    @Test
    void getSmtpHost_ShouldPreferAliasSetter_WhenMixedSettersAreUsed() {
        // set via original setter
        appender.setSmtpHost("initial.host.com");
        // override via alias setter
        appender.setSMTPHost("override.host.com");
        assertEquals("override.host.com", appender.getSmtpHost(), "Alias setter setSMTPHost should overwrite previous value.");
    }

    @Test
    void getSmtpHost_ShouldPreferOriginalSetter_WhenAliasIsUsedFirst() {
        // set via alias setter
        appender.setSMTPHost("initial.host.com");
        // override via original setter
        appender.setSmtpHost("final.host.com");
        assertEquals("final.host.com", appender.getSmtpHost(), "Original setter setSmtpHost should overwrite previous alias value.");
    }
}