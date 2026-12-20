package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_SBTest {

    @Test
    public void testSetFrom() {
        // Arrange: create a concrete SMTPAppender (subclass of SMTPAppenderBase)
        SMTPAppender appender = new SMTPAppender();

        // Act: set the "from" address
        String expectedFrom = "test@example.com";
        appender.setFrom(expectedFrom);

        // Assert: the getter should return the same value that was set
        assertEquals("The from address should be set correctly by setFrom()", expectedFrom, appender.getFrom());
    }
}
