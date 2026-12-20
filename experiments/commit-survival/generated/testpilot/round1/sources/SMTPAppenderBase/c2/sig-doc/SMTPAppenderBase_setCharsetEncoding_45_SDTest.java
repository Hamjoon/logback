package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SDTest {

    @Test
    public void testSetCharsetEncoding() {
        // Create a concrete instance of SMTPAppender (subclass of SMTPAppenderBase)
        SMTPAppender appender = new SMTPAppender();

        // Verify the default charset encoding is UTF-8 as defined in CoreConstants
        assertEquals("Default charset should be UTF-8",
                CoreConstants.UTF_8, appender.getCharsetEncoding());

        // Change the charset encoding to a different, valid value
        String newEncoding = "ISO-8859-1";
        appender.setCharsetEncoding(newEncoding);
        assertEquals("Charset should be updated to the new value",
                newEncoding, appender.getCharsetEncoding());

        // Setting the charset to null should result in a null field (no validation in the setter)
        appender.setCharsetEncoding(null);
        assertNull("Charset should be null after setting null", appender.getCharsetEncoding());
    }
}
