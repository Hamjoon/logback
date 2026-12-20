package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

class SMTPAppenderBase_getSMTPHost_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the non‑abstract behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for the test – we never invoke this path.
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Not needed for the current tests.
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Not needed for the current tests.
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op – sending logic is irrelevant for these tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped and dereferenced after each test.
        if (appender != null) {
            appender.stop();
            appender = null;
        }
    }

    private static Stream<Arguments> provideSetSmtpHostCases() {
        return Stream.of(// empty string is valid
        Arguments.of("mail.example.com", "mail.example.com"), Arguments.of("", ""), Arguments.of(null, null));
    }

    private static Stream<Arguments> provideSetSMTPHostCases() {
        return Stream.of(Arguments.of("smtp.mail.org", "smtp.mail.org"), Arguments.of("   spaced.host   ", "   spaced.host   "));
    }

    private static Stream<Arguments> provideInteractionCases() {
        return Stream.of(// setSmtpHost("first.host") then setSMTPHost("second.host")
        Arguments.of("first.host", "second.host", "second.host"), // setSmtpHost("initial.host") then setSMTPHost(null)
        Arguments.of("initial.host", null, null));
    }

    @Test
    void getSMTPHostReturnsNullWhenNotSet() {
        // By default the host field is not initialised, so the getter should return null.
        assertNull(appender.getSMTPHost(), "Expected getSMTPHost() to return null when no host has been configured");
    }

    @Test
    void getSMTPHostReturnsValueSetViaSetSMTPHost() {
        String expectedHost = "mail.example.com";
        // public API
        appender.setSMTPHost(expectedHost);
        assertEquals(expectedHost, appender.getSMTPHost(), "getSMTPHost() should return the value set via setSMTPHost()");
    }

    @Test
    void getSMTPHostReturnsValueSetViaSetSmtpHost() {
        // The class also provides a lower‑case variant; both affect the same underlying field.
        String expectedHost = "smtp.test.org";
        // lower‑case setter
        appender.setSmtpHost(expectedHost);
        assertEquals(expectedHost, appender.getSMTPHost(), "getSMTPHost() should return the value set via setSmtpHost()");
    }

//     @Test
//     void getSMTPHostReflectsLatestChange() {
//         // First call uses the lower‑case setter.
//         appender.setSmtpHost(firstSet);
//         // Second call uses the camel‑case setter (the alias).
//         appender.setSMTPHost(secondSet);
//         // Verify that the getter reflects the most recent configuration.
//         if (expected == null) {
//             assertNull(appender.getSMTPHost(), "Expected null after overwriting with setSMTPHost(null)");
//         } else {
//             assertEquals(expected, appender.getSMTPHost(), "Getter should reflect the value set by the last setter call");
//         }
//     }

    @ParameterizedTest(name = "[{index}] setSmtpHost(\"{0}\") → expected: {1}")
    @MethodSource("provideSetSmtpHostCases")
    void getSMTPHostAfterSetSmtpHost(String input, String expected) {
        // Act
        appender.setSmtpHost(input);
        // Assert
        if (expected == null) {
            assertNull(appender.getSMTPHost(), "Expected null after setSmtpHost(null)");
        } else {
            assertEquals(expected, appender.getSMTPHost(), "Getter should return the exact value passed to setSmtpHost");
        }
    }

    @ParameterizedTest(name = "[{index}] setSMTPHost(\"{0}\") → expected: {1}")
    @MethodSource("provideSetSMTPHostCases")
    void getSMTPHostAfterSetSMTPHost(String input, String expected) {
        // Act
        appender.setSMTPHost(input);
        // Assert
        if (expected == null) {
            assertNull(appender.getSMTPHost(), "Expected null after setSMTPHost(null)");
        } else {
            assertEquals(expected, appender.getSMTPHost(), "Getter should return the exact value passed to setSMTPHost");
        }
    }

    @Test
    void getSMTPHostReflectsLatestChangeUsingBothSetters() {
        appender.setSMTPHost("first.host");
        assertEquals("first.host", appender.getSMTPHost());
        // Change the value using the other setter and verify the getter reflects the update.
        appender.setSmtpHost("second.host");
        assertEquals("second.host", appender.getSMTPHost(), "The getter should reflect the most recent host configuration");
    }
}