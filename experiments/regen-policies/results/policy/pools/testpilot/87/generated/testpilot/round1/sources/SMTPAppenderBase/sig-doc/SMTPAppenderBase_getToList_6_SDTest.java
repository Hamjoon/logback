package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SDTest {

    @Test
    public void testGetToList() {
        // Create a concrete SMTPAppender (the classic implementation) which extends SMTPAppenderBase
        SMTPAppender appender = new SMTPAppender();

        // Define a comma‑separated list of recipients
        String recipients = "alice@example.com, bob@example.com";
        appender.setTo(recipients);

        // Retrieve the parsed list of PatternLayoutBase objects
        List<PatternLayoutBase<ILoggingEvent>> toList = appender.getToList();

        // Basic sanity checks
        assertNotNull("The toList should never be null", toList);
        assertEquals("The toList should contain two entries", 2, toList.size());

        // Verify that each entry holds the expected pattern (the raw e‑mail address)
        assertEquals("First address pattern is incorrect",
                "alice@example.com", toList.get(0).getPattern());
        assertEquals("Second address pattern is incorrect",
                "bob@example.com", toList.get(1).getPattern());
    }
}
