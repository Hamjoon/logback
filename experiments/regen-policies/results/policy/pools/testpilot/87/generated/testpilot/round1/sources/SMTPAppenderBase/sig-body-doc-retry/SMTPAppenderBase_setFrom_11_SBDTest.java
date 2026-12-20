package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_SBDTest {

    @Test
    public void testSetFrom() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String toPattern) {
                // Simple PatternLayout implementation – the pattern is irrelevant for this test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(toPattern);
                layout.start();
                return layout;
            }
        };

        // Define the expected from address
        String expectedFrom = "test@example.com";

        // Invoke the method under test
        appender.setFrom(expectedFrom);

        // Use reflection to read the protected 'from' field
        Field fromField = SMTPAppenderBase.class.getDeclaredField("from");
        fromField.setAccessible(true);
        String actualFrom = (String) fromField.get(appender);

        // Verify that the field was correctly set
        assertEquals("The from address should be stored exactly as provided", expectedFrom, actualFrom);
    }
}
