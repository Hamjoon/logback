package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setPassword_Test {

    private TestSMTPAppender appender;

    /**
     * A tiny concrete implementation of {@link SMTPAppenderBase} used only for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for the test – we never call this method.
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            throw new UnsupportedOperationException("Not needed for setPassword test");
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            throw new UnsupportedOperationException("Not needed for setPassword test");
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for the test – we never call this method.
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
        }
        appender = null;
    }

    private static Stream<Arguments> basicPasswordProvider() {
        return Stream.of(Arguments.of("Secret123!", "Secret123!"), // empty string
        Arguments.of("", ""), // null handling
        Arguments.of(null, null));
    }

    private static Stream<Arguments> whitespacePasswordProvider() {
        return Stream.of(// three spaces
        Arguments.of("   ", "   "), // leading & trailing spaces
        Arguments.of("  secret  ", "  secret  "));
    }

    @Test
    @DisplayName("setPassword should store the provided non‑null password")
    void testSetPasswordAssignsValue() {
        // given
        String expectedPassword = "s3cr3tP@ss";
        // when
        appender.setPassword(expectedPassword);
        // then
        assertEquals(expectedPassword, appender.getPassword(), "The password stored by the appender should match the value passed to setPassword");
    }

    @Test
    @DisplayName("setPassword should allow null values")
    void testSetPasswordAcceptsNull() {
        // given
        String nullPassword = null;
        // when
        appender.setPassword(nullPassword);
        // then
        assertNull(appender.getPassword(), "The password should be null after calling setPassword with a null argument");
    }

    @ParameterizedTest(name = "{index}: setPassword(''{0}'') → getPassword() = ''{1}''")
    @MethodSource("basicPasswordProvider")
    @DisplayName("setPassword – basic functionality")
    void testSetPasswordBasic(String input, String expected) {
        // when
        appender.setPassword(input);
        // then
        assertEquals(expected, appender.getPassword(), "Password stored should match the value supplied to setPassword");
    }

    @Test
    @DisplayName("setPassword – multiple invocations overwrite previous value")
    void testSetPasswordMultipleCalls() {
        // first call
        appender.setPassword("firstPass");
        assertEquals("firstPass", appender.getPassword(), "After first call password should be 'firstPass'");
        // second call overwrites
        appender.setPassword("secondPass");
        assertEquals("secondPass", appender.getPassword(), "After second call password should be overwritten with 'secondPass'");
    }

    @ParameterizedTest(name = "{index}: setPassword(''{0}'') → getPassword() = ''{1}''")
    @MethodSource("whitespacePasswordProvider")
    @DisplayName("setPassword – whitespace handling")
    void testSetPasswordWhitespace(String input, String expected) {
        appender.setPassword(input);
        assertEquals(expected, appender.getPassword(), "Whitespace should be preserved exactly as supplied");
    }

    @Test
    @DisplayName("setPassword – special characters are stored unchanged")
    void testSetPasswordSpecialCharacters() {
        String special = "!@#$%^&*()_+-=[]{}|;':\\\",./<>?";
        appender.setPassword(special);
        assertEquals(special, appender.getPassword(), "All special punctuation should be stored without alteration");
    }

    @Test
    @DisplayName("setPassword – handles very large password strings")
    void testSetPasswordLargeInput() {
        // Build a string of 10,000 'A' characters.
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('A');
        }
        String largePassword = sb.toString();
        appender.setPassword(largePassword);
        assertEquals(10_000, appender.getPassword().length(), "Stored password length should be exactly 10,000 characters");
        assertTrue(appender.getPassword().chars().allMatch(ch -> ch == 'A'), "All characters in the stored password should be 'A'");
    }

    @Test
    @DisplayName("setPassword – Unicode characters are preserved")
    void testSetPasswordUnicode() {
        String unicode = "pässwörd😊";
        appender.setPassword(unicode);
        assertEquals(unicode, appender.getPassword(), "Unicode characters, including emoji, must be stored without corruption");
    }

    @Test
    @DisplayName("setPassword – control characters are retained")
    void testSetPasswordControlCharacters() {
        String control = "line1\nline2\rline3\tend";
        appender.setPassword(control);
        assertEquals(control, appender.getPassword(), "Newline, carriage‑return and tab characters should be preserved exactly");
    }

    @Test
    @DisplayName("setPassword – returns the same String instance (reference equality)")
    void testSetPasswordReferenceIdentity() {
        // ensure a distinct object
        String passwordRef = new String("identicalRef");
        appender.setPassword(passwordRef);
        assertSame(passwordRef, appender.getPassword(), "The getter should return the exact same String instance that was supplied");
    }

    @Test
    @DisplayName("setPassword – does not modify unrelated fields such as username")
    void testSetPasswordNoSideEffects() {
        // Pre‑set another field to a known value.
        appender.setUsername("originalUser");
        assertEquals("originalUser", appender.getUsername(), "Pre‑condition: username should be set to 'originalUser'");
        // Change password.
        appender.setPassword("newPass");
        // Verify username unchanged.
        assertEquals("originalUser", appender.getUsername(), "Setting password must not alter the username field");
    }
}