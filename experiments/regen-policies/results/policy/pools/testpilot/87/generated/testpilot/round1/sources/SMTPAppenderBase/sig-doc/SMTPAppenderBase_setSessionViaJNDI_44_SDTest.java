package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_SDTest {

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        // Create a concrete instance of the (normally generic) SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {};

        // Verify the default value of the private field 'sessionViaJNDI' is false.
        Field f = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        f.setAccessible(true);
        assertFalse("Default sessionViaJNDI should be false", (Boolean) f.get(appender));

        // Set the flag to true and verify the internal state changes accordingly.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setSessionViaJNDI(true)", (Boolean) f.get(appender));

        // Set the flag back to false and verify again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setSessionViaJNDI(false)", (Boolean) f.get(appender));
    }
}
