package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }
    }

    @Test
    public void testGetToList() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Set a comma‑separated list with irregular spacing
        appender.setTo("alice@example.com,  bob@example.com ,carol@example.com");

        // First call – should parse and cache the list
        List<String> firstCall = appender.getToList();
        assertNotNull(firstCall);
        assertEquals(3, firstCall.size());
        assertEquals("alice@example.com", firstCall.get(0));
        assertEquals("bob@example.com", firstCall.get(1));
        assertEquals("carol@example.com", firstCall.get(2));

        // Second call – should return the same cached list instance
        List<String> secondCall = appender.getToList();
        assertSame(firstCall, secondCall);
    }
}
