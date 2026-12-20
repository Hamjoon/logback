package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CyclicBufferAppender_get_5_SBTest {

    @Test
    public void testGet() {
        // Create an appender for String events
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Configure a small buffer size
        appender.setMaxSize(3);

        // Before the appender is started, get should return null
        assertNull("get() must return null when appender is not started", appender.get(0));

        // Start the appender so that it becomes operational
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Append two events
        appender.doAppend("first");
        appender.doAppend("second");

        // Verify that get returns the correct elements in order
        assertThat(appender.get(0), Matchers.equalTo("first"));
        assertThat(appender.get(1), Matchers.equalTo("second"));

        // Index beyond the current number of elements should yield null
        assertNull("Out‑of‑range index should return null", appender.get(2));

        // Stop the appender and ensure get now returns null again
        appender.stop();
        assertNull("After stop, get() must return null", appender.get(0));
    }
}
