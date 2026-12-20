package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SDTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override public String getSubject() { return null; }
        @Override public String getFrom() { return null; }
        @Override public String getTo() { return null; }
        @Override public String getCc() { return null; }
        @Override public String getBcc() { return null; }
        @Override public String getSMTPHost() { return null; }
        @Override public int getSMTPPort() { return 0; }
        @Override public String getSMTPUsername() { return null; }
        @Override public String getSMTPPassword() { return null; }
        @Override public Layout<Object> getLayout() { return null; }
        @Override public EventEvaluator<Object> getEvaluator() { return null; }
        @Override public CyclicBufferTracker<Object> getCyclicBufferTracker() { return null; }
        @Override public int getCyclicBufferSize() { return 0; }
    }

    @Test
    public void testSetCharsetEncoding() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify the default charset encoding is UTF-8 as defined by CoreConstants
        assertEquals(CoreConstants.UTF_8, appender.getCharsetEncoding());

        // Change the charset encoding and verify the change is reflected
        String newEncoding = "ISO-8859-1";
        appender.setCharsetEncoding(newEncoding);
        assertEquals(newEncoding, appender.getCharsetEncoding());
    }
}
