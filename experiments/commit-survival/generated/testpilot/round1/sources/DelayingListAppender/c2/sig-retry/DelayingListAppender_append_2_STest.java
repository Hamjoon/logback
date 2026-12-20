package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class DelayingListAppender_append_2_STest {

    @Test
    public void testAppend() throws Exception {
        // Create a DelayingListAppender with a short artificial delay
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        // The delay is in milliseconds; 200 ms is enough to observe the effect without slowing the test too much
        appender.setDelay(200); // setDelay expects an int, not a long

        // Append in a separate thread so the test can inspect the list while the delay is in effect
        Thread worker = new Thread(() -> appender.append("payload"));
        worker.start();

        // Immediately after starting the worker the internal list should still be empty
        // DelayingListAppender inherits getList() from ListAppender, but to avoid visibility issues we cast to ListAppender
        assertTrue("List should be empty before the delay expires",
                ((ListAppender<String>) appender).getList().isEmpty());

        // Wait longer than the configured delay and then verify the element has been added
        Thread.sleep(350L); // give a comfortable margin

        assertEquals("List should contain exactly one element after the delay",
                1, ((ListAppender<String>) appender).getList().size());
        assertEquals("The stored element should be the one that was appended",
                "payload", ((ListAppender<String>) appender).getList().get(0));

        // Ensure the worker thread has finished before the test ends
        worker.join();
    }
}
