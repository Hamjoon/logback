package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link DelayingListAppender#append(Object)}.
 */
public class DelayingListAppender_append_2_SBTest {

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

        // ListAppender provides a public getList() method.
        assertThat("The event must be stored in the underlying list",
                appender.getList(), Matchers.hasItem("normal-event"));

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
        assertThat("The interrupted event must still be stored",
                appender.getList(), Matchers.hasItem("interrupted-event"));
    }
}
