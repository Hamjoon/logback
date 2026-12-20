package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;

/**
 * Tests for {@link SMTPAppenderBase#setSMTPHost(String)}.
 * The abstract class SMTPAppenderBase_setSMTPHost_Test* that provides no‑op implementations for the abstract methods.
 */
class SMTPAppenderBase_setSMTPHost_Test {

    private SMTPAppenderBase<String> appender;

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
        // Explicitly stop the appender in case start() was called in future tests.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void setSMTPHost_assignsValueAccessibleViaGetters() {
        // Given
        String expectedHost = "mail.example.com";

        // When
        appender.setSMTPHost(expectedHost);

        // Then
        assertEquals(expectedHost, appender.getSMTPHost(),
                "getSMTPHost() should return the value set via setSMTPHost()");
        assertEquals(expectedHost, appender.getSmtpHost(),
                "getSmtpHost() should return the same value as setSMTPHost()");
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}
     * required for instantiating the abstract class in tests.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No‑op for testing
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return null; // Not needed for these tests
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return null; // Not needed for these tests
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No‑op for testing
        }
    }
}