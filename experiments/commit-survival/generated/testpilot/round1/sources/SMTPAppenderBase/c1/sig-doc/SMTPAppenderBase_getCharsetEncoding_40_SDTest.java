package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getCharsetEncoding()}.
 */
public class SMTPAppenderBase_getCharsetEncoding_40_SDTest {

    @Test
    public void testGetCharsetEncoding() {
        // Create a real‑method mock of the abstract class.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the charset encoding should be null.
        assertNull("Default charset encoding should be null", appender.getCharsetEncoding());

        // Set a charset encoding and verify the getter returns the same value.
        String expected = "UTF-8";
        appender.setCharsetEncoding(expected);
        assertEquals("Getter should return the value set via setter", expected, appender.getCharsetEncoding());

        // Setting it to null should reset the value to null.
        appender.setCharsetEncoding(null);
        assertNull("Getter should return null after setting null", appender.getCharsetEncoding());
    }
}
