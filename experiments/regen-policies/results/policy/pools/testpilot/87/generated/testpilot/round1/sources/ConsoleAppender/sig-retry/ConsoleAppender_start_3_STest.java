package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_start_3_STest {

    @Test
    public void testStart() {
        // Test with System.out target
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget("System.out");
        appender.start();

        assertTrue("Appender should be started for SystemOut target", appender.isStarted());
        assertSame("Output stream must be System.out", System.out, appender.getOutputStream());

        appender.stop();

        // Test with System.err target
        appender.setTarget("System.err");
        appender.start();

        assertTrue("Appender should be started for SystemErr target", appender.isStarted());
        assertSame("Output stream must be System.err", System.err, appender.getOutputStream());

        appender.stop();
    }
}
