package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.CyclicBuffer;

class SMTPAppenderBase_getPassword_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for password tests
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for password tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for password tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for password tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice for AppenderBase).
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> provideSimplePasswordValues() {
        return Stream.of(// empty string
        Arguments.of("", ""), // whitespace‑only string
        Arguments.of("   ", "   "), // special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?`~", "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~"), // very long password (>80 characters)
        Arguments.of("aVeryLongPasswordStringThatExceedsTypicalLengths_0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ", "aVeryLongPasswordStringThatExceedsTypicalLengths_0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"), // Unicode characters
        Arguments.of("päßwörd漢字", "päßwörd漢字"));
    }

    @Test
    @DisplayName("getPassword() returns null when password has not been set")
    void getPasswordReturnsNullWhenUnset() {
        // Given: a newly created appender (password is null by default)
        // When
        String pwd = appender.getPassword();
        // Then
        assertNull(pwd, "Password should be null if not set");
    }

    @Test
    @DisplayName("getPassword() returns the value previously set via setPassword")
    void getPasswordReturnsValueAfterSet() {
        // Given
        String expected = "s3cr3tP@ss";
        appender.setPassword(expected);
        // When
        String actual = appender.getPassword();
        // Then
        assertEquals(expected, actual, "Password returned by getPassword() should match the value set by setPassword()");
    }

    /**
     * Parameterized test that covers several simple password values.
     *
     * @param password the value passed to {@code setPassword}
     * @param expected the expected result of {@code getPassword}
     */
    @ParameterizedTest(name = "[{index}] setPassword(''{0}'') → getPassword() = ''{1}''")
    @MethodSource("provideSimplePasswordValues")
    @DisplayName("getPassword() returns the exact value set via setPassword for various inputs")
    void getPasswordVariousValues(String password, String expected) {
        // When
        appender.setPassword(password);
        String actual = appender.getPassword();
        // Then
        assertEquals(expected, actual, () -> "Expected password '" + expected + "' but got '" + actual + "'");
    }

    @Test
    @DisplayName("setPassword(null) resets the stored password to null")
    void getPasswordReturnsNullAfterReset() {
        // Given a previously set non‑null password
        appender.setPassword("temporary");
        // When resetting to null
        appender.setPassword(null);
        // Then getPassword should return null
        assertNull(appender.getPassword(), "Password should be null after calling setPassword(null)");
    }

    @Test
    @DisplayName("Multiple setPassword calls overwrite previous values")
    void getPasswordMultipleSetCalls() {
        // First call
        appender.setPassword("firstPass");
        // Second call overwrites the first
        appender.setPassword("secondPass");
        // Verify that the last value is retained
        assertEquals("secondPass", appender.getPassword(), "The most recent password should be returned after multiple setPassword calls");
    }

    @Test
    @DisplayName("Password remains accessible after start() and stop() lifecycle calls")
    void getPasswordAfterLifecycle() {
        // Set a password before the lifecycle begins
        String expected = "lifecyclePass";
        appender.setPassword(expected);
        // Start and then stop the appender (these are no‑ops in the minimal subclass,
        // but we invoke them to mimic real usage)
        appender.start();
        appender.stop();
        // The stored password must still be retrievable
        assertEquals(expected, appender.getPassword(), "Password should remain unchanged after start/stop lifecycle");
    }
}