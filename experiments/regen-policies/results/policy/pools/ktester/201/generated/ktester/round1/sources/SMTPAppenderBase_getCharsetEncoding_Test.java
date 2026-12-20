package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import jakarta.mail.Session;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getCharsetEncoding_Test {

    private SMTPAppenderBase<Object> appender;

    /**
     * Concrete test implementation of the abstract {@code SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for charset tests
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for charset tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for charset tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for charset tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        appender = new TestSMTPAppender();
        // The base class expects start() to be called before use in many scenarios,
        // but charset handling does not depend on it. We keep it simple.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the appender if it was started.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void defaultCharsetEncoding_isUTF8() {
        // When a new appender is created, the default charset should be "UTF-8".
        assertEquals("UTF-8", appender.getCharsetEncoding(), "Default charsetEncoding should be UTF-8");
    }

    @Test
    void setCharsetEncoding_changesReturnedValue() {
        // Given a new charset value
        String newCharset = "ISO-8859-1";
        // When we set it via the public setter
        appender.setCharsetEncoding(newCharset);
        // Then the getter should return the new value
        assertEquals(newCharset, appender.getCharsetEncoding(), "CharsetEncoding should reflect the value set via setCharsetEncoding");
    }
}