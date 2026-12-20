package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringListAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create the appender and give it a context before starting it.
        StringListAppender appender = new StringListAppender();
        appender.setContext(new ContextBase());
        appender.start();

        // Verify that the appender reports being started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke the method under test.
        appender.stop();

        // After stop() the appender must report that it is no longer started.
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // Calling stop() a second time must be safe and leave the state unchanged.
        appender.stop();
        assertFalse("Appender should remain stopped after a second stop()", appender.isStarted());
    }
}
