package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Iterator;

/**
 * Tests for {@link AsyncAppenderBase#detachAndStopAllAppenders()}.
 */
public class AsyncAppenderBase_detachAndStopAllAppenders_21_STest {

    /**
     * Verifies that {@code detachAndStopAllAppenders()} detaches every attached
     * appender and invokes {@code stop()} on each of them.
     */
    @Test
    public void testDetachAndStopAllAppenders() {
        // Create a concrete AsyncAppenderBase instance (String events are sufficient for the test)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op: we are only interested in the attach/detach behaviour
            }
        };

        // Create two mock appenders
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Attach the mock appenders
        asyncAppender.addAppender(mockAppender1);
        asyncAppender.addAppender(mockAppender2);

        // Sanity check: both appenders should be attached before the call
        assertTrue(asyncAppender.isAttached(mockAppender1));
        assertTrue(asyncAppender.isAttached(mockAppender2));
        assertEquals(2, countAppenders(asyncAppender));

        // Invoke the method under test
        asyncAppender.detachAndStopAllAppenders();

        // Verify that stop() was called exactly once on each mock (order is not important)
        Mockito.verify(mockAppender1).stop();
        Mockito.verify(mockAppender2).stop();

        // After detaching, the async appender should report no attached appenders
        assertFalse(asyncAppender.isAttached(mockAppender1));
        assertFalse(asyncAppender.isAttached(mockAppender2));
        assertEquals(0, countAppenders(asyncAppender));
    }

    /**
     * Helper that counts the number of attached appenders using the iterator
     * provided by {@link AppenderAttachable#iteratorForAppenders()}.
     */
    private static int countAppenders(AppenderAttachable<?> attachable) {
        int count = 0;
        Iterator<?> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            it.next();
            count++;
        }
        return count;
    }
}
