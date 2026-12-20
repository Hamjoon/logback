package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSessionViaJNDI_44_SBTest {

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                // Not needed for this test
                return null;
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String toPattern) {
                // Not needed for this test
                return null;
            }
        };

        // Access the private 'sessionViaJNDI' field via reflection
        Field sessionViaJNDIField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        sessionViaJNDIField.setAccessible(true);

        // Verify the default value (should be false)
        assertFalse("Default sessionViaJNDI should be false", (Boolean) sessionViaJNDIField.get(appender));

        // Set to true and verify
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting true", (Boolean) sessionViaJNDIField.get(appender));

        // Set back to false and verify
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting false", (Boolean) sessionViaJNDIField.get(appender));
    }
}
