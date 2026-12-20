package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getCharsetEncoding()}.
 */
public class SMTPAppenderBase_getCharsetEncoding_40_STest {

    @Test
    public void testGetCharsetEncoding() {
        // Create a real‑method mock of the abstract class. All concrete methods (including
        // getCharsetEncoding and setCharsetEncoding) will be executed, while abstract
        // methods are left as no‑ops.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the charset encoding should be null.
        assertNull("Default charset encoding should be null", appender.getCharsetEncoding());

        // Set a charset and verify that the getter returns the same value.
        String expected = "UTF-8";
        appender.setCharsetEncoding(expected);
        assertEquals("Getter should return the charset that was set", expected, appender.getCharsetEncoding());

        // Change the charset to another value and verify again.
        String another = "ISO-8859-1";
        appender.setCharsetEncoding(another);
        assertEquals("Getter should reflect the most recent charset setting", another, appender.getCharsetEncoding());
    }
}
