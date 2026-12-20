package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

public class DelayingListAppender_append_2_SBTest {

    @Test
    public void testAppend() throws Exception {
        // ---------- normal (non‑interrupted) execution ----------
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        // set a visible delay (200 ms)
        Field delayField = DelayingListAppender.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        delayField.setLong(appender, 200L);

        long start = System.nanoTime();
        appender.append("normal");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        // verify the element was added
        List<String> list = appender.getList();
        assertEquals(1, list.size());
        assertEquals("normal", list.get(0));

        // verify that at least the configured delay elapsed
        assertTrue("elapsed time should be >= delay", elapsedMs >= 200L);

        // verify that the interrupted flag is false
        Field interruptedField = DelayingListAppender.class.getDeclaredField("interrupted");
        interruptedField.setAccessible(true);
        assertFalse("interrupted flag must be false", interruptedField.getBoolean(appender));

        // ---------- interrupted execution ----------
        DelayingListAppender<String> interruptedAppender = new DelayingListAppender<>();
        delayField.setLong(interruptedAppender, 200L); // same delay

        Thread worker = new Thread(() -> interruptedAppender.append("interrupted"));
        worker.start();

        // give the worker a chance to enter sleep, then interrupt it
        Thread.sleep(50L);
        worker.interrupt();
        worker.join();

        // element must still be added despite interruption
        List<String> interruptedList = interruptedAppender.getList();
        assertEquals(1, interruptedList.size());
        assertEquals("interrupted", interruptedList.get(0));

        // interrupted flag must be true after the sleep was broken
        assertTrue("interrupted flag must be true after interruption",
                interruptedField.getBoolean(interruptedAppender));
    }
}
