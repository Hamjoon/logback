package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class DelayingListAppender_append_2_SBTest {

    /**
     * Helper that extracts the internal list from a {@link DelayingListAppender}
     * via reflection.  The {@code DelayingListAppender} does not expose a
     * {@code getList()} method, but it inherits the private {@code list}
     * field from {@link ListAppender}.
     */
    @SuppressWarnings("unchecked")
    private static <T> List<T> getInternalList(DelayingListAppender<T> appender) throws Exception {
        // The field is declared in ListAppender, not directly in DelayingListAppender.
        Field listField = ListAppender.class.getDeclaredField("list");
        listField.setAccessible(true);
        return (List<T>) listField.get(appender);
    }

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
        List<String> list = getInternalList(appender);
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
        List<String> interruptedList = getInternalList(interruptedAppender);
        assertEquals(1, interruptedList.size());
        assertEquals("interrupted", interruptedList.get(0));

        // interrupted flag must be true after the sleep was broken
        assertTrue("interrupted flag must be true after interruption",
                interruptedField.getBoolean(interruptedAppender));
    }
}
