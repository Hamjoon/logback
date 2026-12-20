package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSubject_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete implementation used only for testing the base class behaviour.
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
        appender = new TestSMTPAppender();
        // The base class expects a Layout; provide a simple mock to avoid NPEs
        // when start() is eventually called (not needed for getSubject, but safe).
        Layout<Object> dummyLayout = mock(Layout.class);
        appender.setLayout(dummyLayout);
        // Minimal configuration required for a successful start() call.
        appender.setSMTPHost("localhost");
        appender.setFrom("test@example.com");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any background threads are stopped if start() was invoked.
        appender.stop();
    }

    @Test
    @DisplayName("getSubject() returns null when no subject has been set")
    void getSubjectReturnsNullByDefault() {
        // When the appender is freshly created, subjectStr is null.
        assertNull(appender.getSubject(), "Subject should be null before any call to setSubject()");
    }

    @Test
    @DisplayName("getSubject() returns the value previously set via setSubject(String)")
    void getSubjectReturnsPreviouslySetValue() {
        String expected = "Test Subject";
        // Act: set a subject and then retrieve it.
        appender.setSubject(expected);
        String actual = appender.getSubject();
        // Assert: the retrieved subject matches the one we set.
        assertEquals(expected, actual, "getSubject() should return the value supplied to setSubject()");
    }

    @Test
    @DisplayName("setSubject(null) results in getSubject() returning null")
    void setSubjectToNullResultsInNull() {
        // Arrange: set a non‑null subject first to ensure the field changes.
        appender.setSubject("initial");
        assertNotNull(appender.getSubject());
        // Act: set the subject to null.
        appender.setSubject(null);
        // Assert: getter now returns null.
        assertNull(appender.getSubject(), "After setting subject to null, getSubject() should return null");
    }

    @Test
    @DisplayName("setSubject(\"\") returns an empty string")
    void getSubjectReturnsEmptyStringWhenSetToEmpty() {
        appender.setSubject("");
        assertEquals("", appender.getSubject(), "Empty string should be returned unchanged");
    }

    @Test
    @DisplayName("setSubject(\"   \") returns the whitespace string unchanged")
    void getSubjectReturnsWhitespaceString() {
        String whitespace = "   ";
        appender.setSubject(whitespace);
        assertEquals(whitespace, appender.getSubject(), "Whitespace‑only subject must be preserved");
    }

    @Test
    @DisplayName("setSubject() with a very long string returns the full string")
    void getSubjectReturnsVeryLongString() {
        // Build a string > 10 000 characters.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10500; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        appender.setSubject(longString);
        assertEquals(longString, appender.getSubject(), "The long subject should be stored without truncation");
    }

    @Test
    @DisplayName("setSubject() with Unicode characters returns the exact string")
    void getSubjectReturnsUnicodeString() {
        String unicode = "测试 – тест – اختبار";
        appender.setSubject(unicode);
        assertEquals(unicode, appender.getSubject(), "Unicode characters must be preserved");
    }

    @Test
    @DisplayName("subject is overwritten by subsequent setSubject() call")
    void getSubjectOverwritesPreviousValue() {
        appender.setSubject("First");
        appender.setSubject("Final subject");
        assertEquals("Final subject", appender.getSubject(), "The last setSubject() call should win");
    }

    @Test
    @DisplayName("subject set before start() remains unchanged after start()")
    void subjectRemainsAfterStart() {
        appender.setSubject("After start");
        // start() should not modify the stored subject
        appender.start();
        assertEquals("After start", appender.getSubject(), "Subject must survive the start() lifecycle call");
    }

    @Test
    @DisplayName("subject is cleared after stop()")
    void subjectClearedAfterStop() {
        appender.setSubject("Temp");
        // start() first to mimic a normal lifecycle; stop() is then invoked.
        appender.start();
        appender.stop();
        // According to the specification, stop() resets the subject.
        assertNull(appender.getSubject(), "Subject should be null after stop() clears internal state");
    }
}