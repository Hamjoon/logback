package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setSMTPHost(String)}.
 *
 * The original test failed because {@link SMTPAppenderBase} has another
 * abstract method {@code makeNewToPatternLayout(String)} that must be
 * implemented in the anonymous subclass used for testing.
 */
public class SMTPAppenderBase_setSMTPHost_13_STest {

    @Test
    public void testSetSMTPHost() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object eventObject) {
                return "test-subject";
            }

            // The abstract method required by SMTPAppenderBase.
            // It is not used by this test, so a simple stub returning null is sufficient.
            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                return null;
            }
        };

        // Verify that a non‑null host is stored correctly
        String expectedHost = "smtp.example.com";
        appender.setSMTPHost(expectedHost);
        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);
        assertEquals("SMTP host should be set to the provided value",
                expectedHost, smtpHostField.get(appender));

        // Verify that setting a null host results in a null field value
        appender.setSMTPHost(null);
        assertNull("SMTP host should be null after setting null", smtpHostField.get(appender));
    }
}
