package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getToList()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only testing configuration handling
        }
    }

    @Test
    public void testGetToList() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Set a comma‑separated list of recipients (including spaces)
        appender.setTo("alice@example.com, bob@example.com ,carol@example.org");

        List<String> toList = appender.getToList();

        // Verify that the list is correctly parsed and trimmed
        assertNotNull("toList should not be null after setting 'to'", toList);
        assertEquals("Expected three e‑mail addresses", 3, toList.size());

        assertEquals("alice@example.com", toList.get(0).trim());
        assertEquals("bob@example.com", toList.get(1).trim());
        assertEquals("carol@example.org", toList.get(2).trim());
    }
}
