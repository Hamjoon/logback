package ch.qos.logback.core.net;

import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getUsername_36_STest {

    @Test
    public void testGetUsername() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Provide a simple PatternLayout implementation required by the abstract class
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // Initialise the layout with the appender's context (if any)
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // By default the username should be null
        assertNull("Username should be null before it is set", appender.getUsername());

        // Set a username and verify that the getter returns the same value
        String expectedUser = "testUser";
        appender.setUsername(expectedUser);
        assertEquals("Getter should return the username that was set", expectedUser, appender.getUsername());
    }
}
