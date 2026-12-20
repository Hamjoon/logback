package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_STest {

    @Test
    public void testSetCharsetEncoding() {
        // Use the concrete SMTPAppender from logback-classic which extends SMTPAppenderBase
        SMTPAppender appender = new SMTPAppender();

        // Initially the charsetEncoding should be null
        assertNull("Initial charsetEncoding should be null", appender.getCharsetEncoding());

        // Set a valid charset and verify it is stored correctly
        String charset = "UTF-8";
        appender.setCharsetEncoding(charset);
        assertEquals("CharsetEncoding should be set to the provided value", charset, appender.getCharsetEncoding());

        // Setting the charset to null should clear the stored value
        appender.setCharsetEncoding(null);
        assertNull("CharsetEncoding should be null after setting null", appender.getCharsetEncoding());
    }
}
