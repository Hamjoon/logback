package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getLocalhost_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete implementation of the abstract {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // No lifecycle logic needed for the test.
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // Not required for the getter test.
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout – not used in these tests.
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Return a dummy layout – not used in these tests.
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No actual appending needed for the getter test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // The appender does not start any background threads for these tests,
        // but calling start() mirrors normal lifecycle usage.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to release any potential resources.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getLocalhost_returnsNullWhenNotSet() {
        // Group: Default localhost value
        // When a new SMTPAppenderBase instance is created and setLocalhost() has never been called,
        // getLocalhost() should return null (the default value of the field).
        String localhost = appender.getLocalhost();
        assertNull(localhost, "Expected localhost to be null before any value is set");
    }

    @Test
    void getLocalhost_returnsValueAfterSet() {
        // Given
        String expected = "my-host.example.com";
        appender.setLocalhost(expected);
        // When
        String actual = appender.getLocalhost();
        // Then
        assertEquals(expected, actual, "Getter should return the value previously set via setLocalhost");
    }

    @Test
    void getLocalhost_returnsValueAfterSet_regularHostname() {
        // Group: Set localhost to a regular hostname
        // After calling setLocalhost("mail.example.com"), getLocalhost() should return the same hostname.
        String expected = "mail.example.com";
        appender.setLocalhost(expected);
        String actual = appender.getLocalhost();
        assertEquals(expected, actual, "Getter should return the value previously set via setLocalhost");
    }

    @Test
    void getLocalhost_returnsEmptyStringWhenSetEmpty() {
        // Group: Set localhost to an empty string
        // When setLocalhost("") is invoked, getLocalhost() should return an empty string (not null).
        String expected = "";
        appender.setLocalhost(expected);
        String actual = appender.getLocalhost();
        assertEquals(expected, actual, "Getter should return an empty string when setLocalhost(\"\") is called");
    }

    @Test
    void getLocalhost_returnsWhitespaceWhenSetWhitespace() {
        // Group: Set localhost to whitespace only
        // Whitespace characters are valid values; after setLocalhost("   "), getLocalhost() should return the same whitespace string.
        String expected = "   ";
        appender.setLocalhost(expected);
        String actual = appender.getLocalhost();
        assertEquals(expected, actual, "Getter should preserve whitespace-only strings");
    }

    @Test
    void getLocalhost_returnsNullWhenSetNullAfterNonNull() {
        // Group: Set localhost to null after a previous non‑null value
        // If setLocalhost(null) is called after a previous value, getLocalhost() should return null.
        // Set an initial non‑null value.
        appender.setLocalhost("initial.host");
        // Now set to null.
        appender.setLocalhost(null);
        String actual = appender.getLocalhost();
        assertNull(actual, "Getter should return null after setLocalhost(null) is called");
    }

    @Test
    void getLocalhost_returnsLongHostname() {
        // Group: Set localhost to a very long hostname
        // The method should store and return long hostname strings without truncation.
        String expected = "a.really.long.hostname.that.exceeds.normal.length.limits.example.com";
        appender.setLocalhost(expected);
        String actual = appender.getLocalhost();
        assertEquals(expected, actual, "Getter should correctly handle very long hostname strings");
    }

    @Test
    void getLocalhost_returnsSpecialCharactersHostname() {
        // Group: Set localhost to a hostname with special characters
        // Special characters such as underscore and hyphen are allowed; after setting, getLocalhost() returns the exact string.
        String expected = "mail_host-01.example-domain.com";
        appender.setLocalhost(expected);
        String actual = appender.getLocalhost();
        assertEquals(expected, actual, "Getter should preserve special characters in the hostname");
    }

    @Test
    void getLocalhost_returnsLastValueAfterMultipleSets() {
        // Group: Multiple successive setLocalhost calls
        // When setLocalhost is called three times in succession, getLocalhost() should reflect the last value supplied.
        appender.setLocalhost("first.host");
        appender.setLocalhost("second.host");
        appender.setLocalhost("third.host");
        String actual = appender.getLocalhost();
        assertEquals("third.host", actual, "Getter should return the most recently set hostname");
    }
}