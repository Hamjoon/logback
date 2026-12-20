package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CyclicBufferAppender_get_5_SBTest {

    @Test
    public void testGet() {
        // Create an appender that works with String events
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Before the appender is started, get(int) must return null
        assertNull("get() should return null when appender is not started", appender.get(0));

        // Configure and start the appender
        appender.setMaxSize(10);   // small buffer for the test
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Append a few events
        appender.doAppend("event-1");
        appender.doAppend("event-2");
        appender.doAppend("event-3");

        // Verify that get(int) returns the correct events in insertion order
        assertThat(appender.get(0), Matchers.equalTo("event-1"));
        assertThat(appender.get(1), Matchers.equalTo("event-2"));
        assertThat(appender.get(2), Matchers.equalTo("event-3"));

        // Verify that an out‑of‑range index returns null (CyclicBuffer returns null for invalid indices)
        assertNull("get() should return null for out‑of‑range index", appender.get(10));
    }
}
