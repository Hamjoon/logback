package ch.qos.logback.core.net;

import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link SMTPAppenderBase#getFrom()}.
 *
 * The abstract {@code SMTPAppenderBase} cannot be instantiated directly,
 * therefore a minimal concrete subclass SMTPAppenderBase_getFrom_Test*/
@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getFrom_Test {

    /** Minimal concrete implementation used only for testing the getters/setters. */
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
            // Return a dummy layout – not used in these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Return a dummy layout – not used in these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for test
        }

        @Override
        protected InternetAddress getAddress(String addressStr) {
            // Simplified address creation for completeness
            try {
                return new InternetAddress(addressStr);
            } catch (Exception e) {
                return null;
            }
        }
    }

    private TestSMTPAppender appender;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects if future tests add more logic.
        appender.stop();
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    @DisplayName("getFrom() returns null when no value has been set")
    void getFromReturnsNullByDefault() {
        // Given: a freshly created appender (setUp already performed)
        // When:
        String result = appender.getFrom();
        // Then:
        assertNull(result, "Expected getFrom() to return null before any value is set");
    }

    @Test
    @DisplayName("setFrom(String) followed by getFrom() returns the same value")
    void setFromThenGetFromReturnsSameValue() {
        // Given:
        String expected = "sender@example.com";
        appender.setFrom(expected);
        // When:
        String actual = appender.getFrom();
        // Then:
        assertEquals(expected, actual, "getFrom() should return the value previously set via setFrom()");
    }

    @Test
    @DisplayName("setFrom(null) results in getFrom() returning null")
    void setFromNullResultsInNull() {
        // Given:
        appender.setFrom(null);
        // When:
        String actual = appender.getFrom();
        // Then:
        assertNull(actual, "Setting from to null should make getFrom() return null");
    }
}