package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the behaviour of {@link DelayingListAppender#append(Object)}.
 * The test verifies that:
 * <ul>
 *   <li>The configured delay is respected.</li>
 *   <li>The element is added to the underlying list.</li>
 *   <li>If the thread is interrupted during the sleep, the {@code interrupted}
 *       flag is set to {@code true} and the element is still appended.</li>
 * </ul>
 */
public class DelayingListAppender_append_2_SBTest {

    /**
     * Retrieves the internal list from a {@link ListAppender} (or any subclass such as
     * {@link DelayingListAppender}) via reflection. The {@code list} field is package‑private
     * in Logback's {@code ListAppender}, so we need reflection to access it in the test.
     */
    @SuppressWarnings("unchecked")
    private static <T> List<T> getInternalList(ListAppender<T> appender) throws Exception {
        Field listField = ListAppender.class.getDeclaredField("list");
        listField.setAccessible(true);
        return (List<T>) listField.get(appender);
    }

    @Test
    public void testAppend() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal (non‑interrupted) append – verify delay and list content
        // -----------------------------------------------------------------
        DelayingListAppender<String> normalAppender = new DelayingListAppender<>();
        normalAppender.start();

        // set a small delay (50 ms) via reflection – the class does not expose a setter
        Field delayField = DelayingListAppender.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        delayField.setLong(normalAppender, 50L);

        long start = System.nanoTime();
        normalAppender.append("normal");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        // the elapsed time should be at least the configured delay (allow 10 ms tolerance)
        assertThat(elapsedMs, Matchers.greaterThanOrEqualTo(40L));

        // the element must be present in the internal list
        List<String> normalList = getInternalList(normalAppender);
        assertThat(normalList, Matchers.contains("normal"));

        // -----------------------------------------------------------------
        // 2. Interrupted append – verify flag and list content
        // -----------------------------------------------------------------
        DelayingListAppender<String> interruptedAppender = new DelayingListAppender<>();
        interruptedAppender.start();

        // longer delay so we have time to interrupt the thread
        delayField.setLong(interruptedAppender, 200L);

        Thread t = new Thread(() -> interruptedAppender.append("interrupted"));
        t.start();

        // give the thread a moment to enter sleep, then interrupt it
        Thread.sleep(20L);
        t.interrupt();

        // wait for the thread to finish
        t.join();

        // the interrupted flag must be true
        Field interruptedField = DelayingListAppender.class.getDeclaredField("interrupted");
        interruptedField.setAccessible(true);
        boolean wasInterrupted = interruptedField.getBoolean(interruptedAppender);
        assertTrue("Appender should have recorded an interruption", wasInterrupted);

        // the element must still be present in the list despite the interruption
        List<String> interruptedList = getInternalList(interruptedAppender);
        assertThat(interruptedList, Matchers.contains("interrupted"));
    }
}
