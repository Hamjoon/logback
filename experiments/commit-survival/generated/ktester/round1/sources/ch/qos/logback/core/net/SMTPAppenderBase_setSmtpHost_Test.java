package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSmtpHost_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete subclass that satisfies the abstract contract of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for test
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
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice for AppenderBase subclasses).
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the arguments for {@link #setSmtpHost_basicFunctionality(String, String)}.
     */
    private static Stream<Arguments> smtpHostProvider() {
        return Stream.of(// normal, non‑empty host name
        Arguments.of("mail.example.com", "mail.example.com"), // empty string – should be stored as‑is
        Arguments.of("", ""), // null – should result in a null value
        Arguments.of(null, null), // whitespace‑only string – stored without trimming
        Arguments.of("   ", "   "));
    }

    @Test
    void setSmtpHost_assignsProvidedValue() {
        // GIVEN
        String expectedHost = "smtp.example.com";
        // WHEN
        appender.setSmtpHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSmtpHost(), "The SMTP host set via setSmtpHost should be returned by getSmtpHost");
    }

    @Test
    void setSmtpHost_allowsNullValue() {
        // GIVEN
        String expectedHost = null;
        // WHEN
        appender.setSmtpHost(expectedHost);
        // THEN
        assertNull(appender.getSmtpHost(), "Setting a null SMTP host should result in a null value from getSmtpHost");
    }

    /**
     * Parameterized test covering the basic value‑storage scenarios:
     * <ul>
     *   <li>regular host name</li>
     *   <li>empty string</li>
     *   <li>null value</li>
     *   <li>whitespace‑only string</li>
     * </ul>
     * The expectation is that {@link SMTPAppenderBase#getSmtpHost()} returns exactly
     * what was supplied to {@code setSmtpHost}.
     */
    @ParameterizedTest(name = "{index}: setSmtpHost(''{0}'') → getSmtpHost() == ''{1}''")
    @MethodSource("smtpHostProvider")
    void setSmtpHost_basicFunctionality(String input, String expected) {
        // WHEN
        appender.setSmtpHost(input);
        // THEN
        assertEquals(expected, appender.getSmtpHost(), "The SMTP host set via setSmtpHost should be returned unchanged by getSmtpHost");
    }

    /**
     * Verifies that invoking {@code setSmtpHost} does **not** modify other
     * configuration properties such as {@code username}, {@code password}
     * and {@code localhost}.
     */
    @Test
    void setSmtpHost_doesNotAffectOtherFields() {
        // GIVEN – set some unrelated fields to known values
        String originalUsername = "user123";
        String originalPassword = "secret";
        String originalLocalhost = "myhost.local";
        appender.setUsername(originalUsername);
        appender.setPassword(originalPassword);
        appender.setLocalhost(originalLocalhost);
        // WHEN – change only the SMTP host
        String newHost = "smtp.host.com";
        appender.setSmtpHost(newHost);
        // THEN – the unrelated fields must remain unchanged
        assertEquals(originalUsername, appender.getUsername(), "setSmtpHost must not modify the username property");
        assertEquals(originalPassword, appender.getPassword(), "setSmtpHost must not modify the password property");
        assertEquals(originalLocalhost, appender.getLocalhost(), "setSmtpHost must not modify the localhost property");
        // Also verify that the host itself was stored correctly
        assertEquals(newHost, appender.getSmtpHost(), "The SMTP host should be stored correctly");
    }
}