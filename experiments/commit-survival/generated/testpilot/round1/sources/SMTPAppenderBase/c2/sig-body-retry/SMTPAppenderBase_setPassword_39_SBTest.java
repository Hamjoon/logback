package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SMTPAppenderBase_setPassword_39_SBTest {

    @Test
    public void testSetPassword() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String getSubject(Object eventObject) {
                return null;
            }

            @Override
            protected String getBody(Object eventObject) {
                return null;
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Not needed for this test; return null
                return null;
            }
        };

        // First, set a non‑null password and verify the internal field is updated
        String pwd = "s3cr3tP@ss";
        appender.setPassword(pwd);

        Field passwordField = SMTPAppenderBase.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object storedPwd = passwordField.get(appender);
        assertEquals("Password should be stored exactly as set", pwd, storedPwd);

        // Then, set a null password and verify the field becomes null
        appender.setPassword(null);
        Object storedNullPwd = passwordField.get(appender);
        assertNull("Password should be null after setting null", storedNullPwd);
    }
}
