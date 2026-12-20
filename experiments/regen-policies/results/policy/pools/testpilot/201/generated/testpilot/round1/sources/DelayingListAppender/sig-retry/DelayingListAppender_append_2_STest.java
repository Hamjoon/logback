package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests the {@code append(E)} method of {@link DelayingListAppender}.
 */
public class DelayingListAppender_append_2_STest {

    @Test
    public void testAppend() {
        // Arrange: create a DelayingListAppender with a known delay
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        int expectedDelayMs = 200;               // setDelay expects an int
        appender.setDelay(expectedDelayMs);

        // Act: append an element and measure the elapsed time
        long start = System.currentTimeMillis();
        appender.append("test-message");
        long elapsed = System.currentTimeMillis() - start;

        // Assert: the delay was respected
        assertTrue("The append method should have delayed at least " + expectedDelayMs + " ms",
                elapsed >= expectedDelayMs);

        // Assert: the element was actually added to the underlying list.
        // ListAppender (the superclass) provides a public getList() method.
        List<String> list = ((ListAppender<String>) appender).getList();
        assertEquals("Exactly one element should have been appended", 1, list.size());
        assertEquals("The appended element should be present in the list",
                "test-message", list.get(0));
    }
}
