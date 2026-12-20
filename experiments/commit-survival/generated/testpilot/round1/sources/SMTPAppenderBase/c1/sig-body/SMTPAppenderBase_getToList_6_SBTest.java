package ch.qos.logback.core.net;

import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SBTest {

    @Test
    public void testGetToList() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<ILoggingEvent> appender = new SMTPAppenderBase<ILoggingEvent>() {
            @Override
            protected void append(ILoggingEvent eventObject) {
                // No‑op for this test
            }
        };

        // Initially the list should be empty
        List<PatternLayoutBase<ILoggingEvent>> initialList = appender.getToList();
        assertNotNull("The returned list must never be null", initialList);
        assertTrue("Initially the to‑list should be empty", initialList.isEmpty());

        // Use the public API to set a comma‑separated list of recipients
        appender.setTo("alice@example.com, bob@example.com");

        // Retrieve the list again
        List<PatternLayoutBase<ILoggingEvent>> toList = appender.getToList();

        // Verify that the list now contains two PatternLayout instances
        assertEquals("There should be two entries after setting two addresses", 2, toList.size());

        // The concrete type used by SMTPAppenderBase is PatternLayout
        assertTrue(toList.get(0) instanceof PatternLayout);
        assertTrue(toList.get(1) instanceof PatternLayout);

        // Verify that each PatternLayout holds the correct pattern (the e‑mail address)
        assertEquals("alice@example.com", toList.get(0).getPattern());
        assertEquals("bob@example.com", toList.get(1).getPattern());
    }
}
