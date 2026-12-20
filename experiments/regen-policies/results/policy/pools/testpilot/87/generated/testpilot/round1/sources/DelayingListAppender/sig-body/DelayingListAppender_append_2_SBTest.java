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
 *   <li>The configured delay is honoured when the thread is not interrupted.</li>
 *   <li>The element is always added to the underlying list.</li>
 *   <li>If the thread is interrupted, the {@code interrupted} flag is set and the delay is skipped.</li>
 * </ul>
 */
public class DelayingListAppender_append_2_SBTest {

    @Test
    public void testAppend() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal execution – delay should be applied and element stored.
        // -----------------------------------------------------------------
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        // configure a visible delay (100 ms)
        appender.setDelay(100L);
        // ListAppender needs to be started before use
        appender.start();

        long startNs = System.nanoTime();
        appender.append("first");
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // the elapsed time must be at least the configured delay (allow 10 ms tolerance)
        assertTrue("Delay was not applied (elapsed " + elapsedMs + " ms)", elapsedMs >= 90L);

        // the element must be present in the internal list
        List<String> list = appender.getList();
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));

        // -----------------------------------------------------------------
        // 2. Interrupted execution – flag should be set, delay skipped.
        // -----------------------------------------------------------------
        // interrupt the current thread before calling append
        Thread.currentThread().interrupt();

        long startNsInterrupted = System.nanoTime();
        appender.append("second");
        long elapsedInterruptedMs = (System.nanoTime() - startNsInterrupted) / 1_000_000L;

        // clear the interrupt status for the rest of the test
        Thread.interrupted();

        // the delay should have been bypassed (allow a small overhead)
        assertTrue("Sleep was not bypassed on interruption (elapsed " + elapsedInterruptedMs + " ms)",
                elapsedInterruptedMs < 30L);

        // verify that the internal 'interrupted' flag was set to true
        Field interruptedField = DelayingListAppender.class.getDeclaredField("interrupted");
        interruptedField.setAccessible(true);
        boolean interruptedFlag = (Boolean) interruptedField.get(appender);
        assertTrue("Appender did not record the interruption", interruptedFlag);

        // the second element must also be stored
        assertEquals(2, list.size());
        assertEquals("second", list.get(1));
    }
}
