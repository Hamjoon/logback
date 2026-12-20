package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSSL_34_SBTest {

    @Test
    public void testSetSSL() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // ensure the layout has a context (inherited from AppenderBase)
                layout.setContext(getContext());
                layout.start();
                return layout;
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op for the purpose of this test
            }
        };

        // Access the private 'ssl' field via reflection
        Field sslField = SMTPAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);

        // Default value should be false
        assertFalse("SSL should be false by default", sslField.getBoolean(appender));

        // Set to true and verify
        appender.setSSL(true);
        assertTrue("SSL should be true after setSSL(true)", sslField.getBoolean(appender));

        // Set back to false and verify
        appender.setSSL(false);
        assertFalse("SSL should be false after setSSL(false)", sslField.getBoolean(appender));
    }
}
