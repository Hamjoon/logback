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

class SMTPAppenderBase_getPassword_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the getter/setter behaviour.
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
        // Create a fresh instance before each test to avoid state leakage.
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

    private static Stream<Arguments> provideSpecialPasswordValues() {
        return Stream.of(// Very long password (100 'a')
        Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), // Special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?"), // Unicode characters including emoji
        Arguments.of("päßwörd😊"));
    }

    @Test
    @DisplayName("getPassword() returns null when password has not been set")
    void getPasswordReturnsNullByDefault() {
        // Given – a newly created appender (no password set)
        // When
        String pwd = appender.getPassword();
        // Then
        assertNull(pwd, "Password should be null before any call to setPassword()");
    }

    @Test
    @DisplayName("getPassword() returns the value previously set via setPassword(String)")
    void getPasswordReturnsValueSetBySetter() {
        // Given
        String expected = "s3cr3tP@ssw0rd!";
        appender.setPassword(expected);
        // When
        String actual = appender.getPassword();
        // Then
        assertEquals(expected, actual, "Password returned by getPassword() should match the value supplied to setPassword()");
    }

    @Test
    @DisplayName("getPassword() returns empty string when setPassword(\"\") is used")
    void getPasswordReturnsEmptyString() {
        appender.setPassword("");
        assertEquals("", appender.getPassword(), "Password should be an empty string, not null, after setting \"\"");
    }

    @Test
    @DisplayName("getPassword() returns whitespace string unchanged")
    void getPasswordReturnsWhitespaceString() {
        String ws = "   ";
        appender.setPassword(ws);
        assertEquals(ws, appender.getPassword(), "Password consisting only of whitespace must be returned unchanged");
    }

    @Test
    @DisplayName("getPassword() returns null after resetting password to null")
    void getPasswordReturnsNullAfterReset() {
        appender.setPassword("initial");
        appender.setPassword(null);
        assertNull(appender.getPassword(), "After calling setPassword(null) the getter should return null");
    }

    @ParameterizedTest(name = "{index}: setPassword(''{0}'') → getPassword() = ''{0}''")
    @MethodSource("provideSpecialPasswordValues")
    @DisplayName("Password getter works for various special and Unicode inputs")
    void getPasswordWorksForSpecialValues(String input) {
        appender.setPassword(input);
        assertEquals(input, appender.getPassword(), "Password should be returned exactly as it was set");
    }

    @Test
    @DisplayName("Password getter reflects the most recent value after multiple sets")
    void getPasswordReflectsMostRecentSet() {
        appender.setPassword("firstPwd");
        appender.setPassword("secondPwd");
        assertEquals("secondPwd", appender.getPassword(), "Getter must return the last value assigned via setPassword()");
    }

    @Test
    @DisplayName("Calling setPassword(null) when password is already null is idempotent")
    void setPasswordNullIdempotent() {
        // Ensure initial state is null
        assertNull(appender.getPassword(), "Initial password should be null");
        // Call setPassword(null) twice
        appender.setPassword(null);
        appender.setPassword(null);
        assertNull(appender.getPassword(), "Password should remain null after repeated setPassword(null) calls");
    }
}