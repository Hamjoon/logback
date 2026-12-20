package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SBDTest {

    @Test
    public void testSetCharsetEncoding() throws Exception {
        // Use the concrete SMTPAppender (a subclass of SMTPAppenderBase) to avoid having to
        // implement the many abstract methods of SMTPAppenderBase.
        SMTPAppender appender = new SMTPAppender();

        // Verify the default charset encoding is UTF-8 (as defined in CoreConstants).
        assertEquals(CoreConstants.UTF_8, getCharsetEncodingViaReflection(appender));

        // Change the charset encoding.
        String newEncoding = "ISO-8859-1";
        appender.setCharsetEncoding(newEncoding);

        // Verify that the new value has been stored.
        assertEquals(newEncoding, getCharsetEncodingViaReflection(appender));
    }

    /**
     * Helper that uses reflection to read the protected {@code charsetEncoding}
     * field defined in {@link SMTPAppenderBase}.
     */
    private static String getCharsetEncodingViaReflection(SMTPAppender appender) throws Exception {
        Field f = SMTPAppenderBase.class.getDeclaredField("charsetEncoding");
        f.setAccessible(true);
        return (String) f.get(appender);
    }
}
