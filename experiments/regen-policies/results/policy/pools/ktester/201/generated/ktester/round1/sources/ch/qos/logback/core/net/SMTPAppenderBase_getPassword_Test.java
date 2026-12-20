package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SMTPAppenderBase_getPassword_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete implementation of {@link SMTPAppenderBase} used for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /**
         * No‑op implementation – not needed for the password tests.
         */
        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        /**
         * No‑op implementation – not needed for the password tests.
         */
        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // nothing to fill
        }

        /**
         * No‑op implementation – not needed for the password tests.
         */
        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        /**
         * No‑op implementation – not needed for the password tests.
         */
        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return null;
        }

        /**
         * No‑op implementation – not needed for the password tests.
         */
        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // nothing to append
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects in other tests.
        appender.stop();
    }

    /**
     * Provides a variety of password values covering normal, empty, and whitespace-only strings.
     */
    private static Stream<Arguments> passwordProvider() {
        return Stream.of(Arguments.of("mySecretPassword", "mySecretPassword"), // empty string
        Arguments.of("", ""), // whitespace-only string
        Arguments.of("   ", "   "));
    }

    @Test
    @DisplayName("getPassword() returns null when password has not been set")
    void getPassword_returnsNullByDefault() {
        // When no password is configured, the internal field should be null.
        assertNull(appender.getPassword(), "Password should be null before any call to setPassword()");
    }

    @Test
    @DisplayName("getPassword() returns the value previously set via setPassword(String)")
    void getPassword_returnsValueSetBySetter() {
        // Given
        String expectedPassword = "s3cr3tP@ssw0rd!";
        appender.setPassword(expectedPassword);
        // When
        String actualPassword = appender.getPassword();
        // Then
        assertEquals(expectedPassword, actualPassword, "getPassword() should return the exact value supplied to setPassword()");
    }

    @Test
    @DisplayName("setPassword(null) results in getPassword() returning null")
    void setPassword_nullResultsInNullPassword() {
        // Given
        appender.setPassword(null);
        // When
        String actualPassword = appender.getPassword();
        // Then
        assertNull(actualPassword, "Setting a null password should make getPassword() return null");
    }

    @ParameterizedTest(name = "[{index}] setPassword(''{0}'') → getPassword() == ''{1}''")
    @MethodSource("passwordProvider")
    @DisplayName("setPassword(String) → getPassword() returns the same value")
    void setPassword_thenGetPassword_returnsSameValue(String setValue, String expected) {
        // When a password (including empty or whitespace strings) is set,
        // the getter must return the exact same reference/value.
        appender.setPassword(setValue);
        assertEquals(expected, appender.getPassword(), "getPassword() should return the exact value supplied to setPassword()");
    }

    @Test
    @DisplayName("setPassword(null) after a non‑null value clears the password")
    void setPassword_nullAfterNonNull_clearsPassword() {
        // First set a non‑null password.
        appender.setPassword("initial");
        // Then clear it.
        appender.setPassword(null);
        // The getter should now return null.
        assertNull(appender.getPassword(), "After setting a non‑null password and then null, getPassword() must return null");
    }
}
