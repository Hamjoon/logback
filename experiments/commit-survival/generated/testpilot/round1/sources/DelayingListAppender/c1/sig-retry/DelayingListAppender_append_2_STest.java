package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@code append(E)} method of {@link DelayingListAppender}.
 * The test verifies that:
 * <ul>
 *   <li>The element is added to the underlying list.</li>
 *   <li>The configured delay is respected (the method takes at least the
 *       configured number of milliseconds to return).</li>
 * </ul>
 */
public class DelayingListAppender_append_2_STest {

    @Test
    public void testAppend() {
        // Arrange: create a DelayingListAppender with a small, measurable delay.
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        int configuredDelayMs = 50;               // 50 ms delay (int, because setDelay expects int)
        appender.setDelay(configuredDelayMs);     // configure the delay

        // Act: record the time before and after the call to append.
        long startNs = System.nanoTime();
        appender.append("sample-event");
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // Assert: the element must be present in the internal list.
        // DelayingListAppender does not expose getList() directly, so we cast to ListAppender.
        ListAppender<String> listAppender = (ListAppender<String>) appender;
        assertEquals("The list should contain exactly one element after append",
                1, listAppender.getList().size());
        assertEquals("The stored element must be the one that was appended",
                "sample-event", listAppender.getList().get(0));

        // Assert: the elapsed time must be at least the configured delay (allow a small tolerance).
        long toleranceMs = 10L; // account for scheduling jitter
        assertTrue("append() should respect the configured delay (expected >= " + configuredDelayMs + " ms)",
                elapsedMs >= (configuredDelayMs - toleranceMs));
    }
}
