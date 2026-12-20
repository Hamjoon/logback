package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_SBDTest {

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        // Create a real‑method mock of the abstract class. Abstract methods will return
        // default values (null, 0, false) which is sufficient for this test.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>)
                Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify default value (should be false as per Javadoc)
        Field flagField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        flagField.setAccessible(true);
        assertFalse("Default sessionViaJNDI should be false", (Boolean) flagField.get(appender));

        // Set to true and verify
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setSessionViaJNDI(true)",
                (Boolean) flagField.get(appender));

        // Set back to false and verify again
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setSessionViaJNDI(false)",
                (Boolean) flagField.get(appender));
    }
}
