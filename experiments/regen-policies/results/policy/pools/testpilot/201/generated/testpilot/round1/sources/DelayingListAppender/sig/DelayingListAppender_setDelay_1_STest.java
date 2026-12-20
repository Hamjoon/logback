package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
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
        DelayingListAppender<ILoggingEvent> appender = new DelayingListAppender<>();
        appender.start();

        // Mock a logging event – the content is irrelevant for the delay test
        ILoggingEvent event = Mockito.mock(ILoggingEvent.class);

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
