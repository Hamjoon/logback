package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link DelayingListAppender#append(Object)}.
 */
public class DelayingListAppender_append_2_SBTest {

    /**
     * Retrieves the internal list used by {@link ListAppender}.
     *
     * @param appender the appender instance
     * @param <T>      the type of the logged events
     * @return the list that stores the appended events
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static <T> List<T> getInternalList(DelayingListAppender<T> appender) throws Exception {
        // ListAppender defines a protected field named "list". We obtain it via reflection.
        Field listField = ListAppender.class.getDeclaredField("list");
        listField.setAccessible(true);
        return (List<T>) listField.get(appender);
    }

    @Test
    public void testAppend() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a DelayingListAppender with a known delay (200 ms)
        // -----------------------------------------------------------------
        DelayingListAppender<String> appender = new DelayingListAppender<>();

        // The delay field is private in DelayingListAppender; set it via reflection.
        Field delayField = DelayingListAppender.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        long expectedDelayMs = 200L;
        delayField.setLong(appender, expectedDelayMs);

        // -----------------------------------------------------------------
        // 2. Verify that a normal append respects the delay and stores the event
        // -----------------------------------------------------------------
        long startNs = System.nanoTime();
        appender.append("normal-event");
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        assertTrue("The append should have been delayed at least " + expectedDelayMs + " ms",
                elapsedMs >= expectedDelayMs);

        // Verify that the event was stored in the underlying list.
        List<String> listAfterNormal = getInternalList(appender);
        assertThat("The event must be stored in the underlying list",
                listAfterNormal, Matchers.hasItem("normal-event"));

        // -----------------------------------------------------------------
        // 3. Verify behaviour when the thread is interrupted during the sleep
        // -----------------------------------------------------------------
        Thread worker = new Thread(() -> {
            // This call will hit the Thread.sleep inside append()
            appender.append("interrupted-event");
        });

        worker.start();
        // Give the worker a little time to enter the sleep state
        Thread.sleep(50);
        // Interrupt the thread while it is sleeping
        worker.interrupt();
        // Wait for the worker to finish
        worker.join();

        // After an interruption, DelayingListAppender should set its 'interrupted' flag.
        Field interruptedField = DelayingListAppender.class.getDeclaredField("interrupted");
        interruptedField.setAccessible(true);
        boolean wasInterrupted = interruptedField.getBoolean(appender);
        assertTrue("The appender must record that it was interrupted", wasInterrupted);

        // Even after interruption the event should still be appended.
        List<String> listAfterInterrupt = getInternalList(appender);
        assertThat("The interrupted event must still be stored",
                listAfterInterrupt, Matchers.hasItem("interrupted-event"));
    }
}
