package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

class SMTPAppenderBase_setPassword_Test {

    private SMTPAppenderBase<Object> appender;

    /**
     * Minimal concrete subclass used only for testing the non‑abstract behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering references remain.
        appender = null;
    }

    private static Stream<Arguments> typicalUsageProvider() {
        return Stream.of(Arguments.of("Secret123!", "Secret123!"), // empty string
        Arguments.of("", ""), // null
        Arguments.of(null, null));
    }

    private static Stream<String> whitespaceProvider() {
        return Stream.of(// three spaces
        "   ", // leading & trailing spaces
        "  secret  ");
    }

    @Test
    @DisplayName("setPassword should store the supplied password")
    void setPasswordStoresValue() {
        // given
        String expectedPassword = "s3cr3tP@ssw0rd";
        // when
        appender.setPassword(expectedPassword);
        // then
        assertEquals(expectedPassword, appender.getPassword(), "The password retrieved via getPassword() must match the value set by setPassword()");
    }

    @Test
    @DisplayName("setPassword should accept null values")
    void setPasswordAcceptsNull() {
        // when
        appender.setPassword(null);
        // then
        assertNull(appender.getPassword(), "The password should be null after calling setPassword(null)");
    }

    @ParameterizedTest(name = "{index} => password=''{0}'', expected=''{1}''")
    @MethodSource("typicalUsageProvider")
    @DisplayName("setPassword - typical usage")
    void setPasswordTypicalUsage(String password, String expected) {
        // when
        appender.setPassword(password);
        // then
        assertEquals(expected, appender.getPassword(), "Password stored does not match the expected value.");
    }

    @ParameterizedTest(name = "{index} => password=''{0}''")
    @MethodSource("whitespaceProvider")
    @DisplayName("setPassword - whitespace handling")
    void setPasswordWhitespaceHandling(String password) {
        // when
        appender.setPassword(password);
        // then
        assertEquals(password, appender.getPassword(), "Whitespace should be preserved exactly as supplied.");
    }

    @Test
    @DisplayName("setPassword - large input (10,000 characters)")
    void setPasswordLargeInput() {
        // given
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('A');
        }
        String longPassword = sb.toString();
        // when
        appender.setPassword(longPassword);
        // then
        assertNotNull(appender.getPassword(), "Password should not be null for large input.");
        assertEquals(10_000, appender.getPassword().length(), "Password length should be exactly 10,000 characters.");
        assertEquals(longPassword, appender.getPassword(), "The stored password must be identical to the supplied long string.");
    }

    @Test
    @DisplayName("setPassword - Unicode characters")
    void setPasswordUnicodeCharacters() {
        // given
        String unicodePassword = "パスワード🔒😊";
        // when
        appender.setPassword(unicodePassword);
        // then
        assertEquals(unicodePassword, appender.getPassword(), "Unicode characters must be preserved unchanged.");
    }

    @Test
    @DisplayName("setPassword - multiple sequential assignments")
    void setPasswordMultipleSequentialAssignments() {
        // first assignment
        appender.setPassword("firstPass");
        assertEquals("firstPass", appender.getPassword(), "First password should be stored correctly.");
        // second assignment overwrites the first
        appender.setPassword("secondPass");
        assertEquals("secondPass", appender.getPassword(), "Second password should overwrite the first one.");
    }

    @Test
    @DisplayName("setPassword - special and control characters")
    void setPasswordSpecialAndControlCharacters() {
        // contains newline, tab, backslash, and backspace
        String specialPassword = "line1\nline2\t\\backspace\b";
        // when
        appender.setPassword(specialPassword);
        // then
        assertEquals(specialPassword, appender.getPassword(), "Control characters must be stored exactly as provided.");
    }
}