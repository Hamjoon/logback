package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DelayingListAppender#setDelay(int)}.
 */
public class DelayingListAppender_setDelay_1_STest {

    @Test
    public void testSetDelay() throws Exception {
        // Create the appender and start it (required by AppenderBase)
        DelayingListAppender<Object> appender = new DelayingListAppender<>();
        appender.start();

        // Use a simple dummy object as the logging event – its content is irrelevant for the delay test
        Object event = new Object();

        // -----------------------------------------------------------------
        // 1) Verify that a positive delay is actually respected
        // -----------------------------------------------------------------
        int delayMs = 200;
        appender.setDelay(delayMs);

        long start = System.currentTimeMillis();
        appender.doAppend(event);               // triggers the delayed add
        long elapsed = System.currentTimeMillis() - start;

        assertTrue("Expected at least " + delayMs + " ms delay, but got " + elapsed + " ms",
                elapsed >= delayMs);

        // -----------------------------------------------------------------
        // 2) Verify that a zero delay results in (near) immediate processing
        // -----------------------------------------------------------------
        appender.setDelay(0);

        start = System.currentTimeMillis();
        appender.doAppend(event);
        elapsed = System.currentTimeMillis() - start;

        // Allow a small margin for execution overhead
        assertTrue("Expected near‑zero delay, but got " + elapsed + " ms", elapsed < 50);

        // Clean up
        appender.stop();
    }
}
