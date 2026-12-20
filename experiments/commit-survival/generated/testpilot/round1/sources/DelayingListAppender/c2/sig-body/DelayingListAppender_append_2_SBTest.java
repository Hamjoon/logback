package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        @SuppressWarnings("unchecked")
        List<String> normalList = ((ListAppender<String>) normalAppender).getList();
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
        @SuppressWarnings("unchecked")
        List<String> interruptedList = ((ListAppender<String>) interruptedAppender).getList();
        assertThat(interruptedList, Matchers.contains("interrupted"));
    }
}
