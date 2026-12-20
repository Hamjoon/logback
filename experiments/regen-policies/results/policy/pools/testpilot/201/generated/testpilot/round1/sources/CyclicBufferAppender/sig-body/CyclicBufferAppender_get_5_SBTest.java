package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_get_5_SBTest {

    @Test
    public void testGet() {
        // 1. Verify that get(i) returns null when the appender has not been started.
        CyclicBufferAppender<String> notStartedAppender = new CyclicBufferAppender<>();
        notStartedAppender.setMaxSize(5); // size is irrelevant here
        assertNull("get() should return null when appender is not started", notStartedAppender.get(0));

        // 2. Verify that get(i) returns the correct element after the appender is started.
        CyclicBufferAppender<String> startedAppender = new CyclicBufferAppender<>();
        startedAppender.setMaxSize(5);
        startedAppender.start();               // initialise the internal CyclicBuffer
        startedAppender.append("first");
        startedAppender.append("second");
        startedAppender.append("third");

        // The buffer preserves insertion order, so index 0 -> "first", 1 -> "second", 2 -> "third"
        assertEquals("first", startedAppender.get(0));
        assertEquals("second", startedAppender.get(1));
        assertEquals("third", startedAppender.get(2));

        // 3. Verify that an out‑of‑range index yields null (the underlying CyclicBuffer returns null for such cases)
        assertNull("get() should return null for an index beyond the buffer size", startedAppender.get(10));
    }
}
