package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.InOrder;
import ch.qos.logback.core.Appender;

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
        assertEquals(2, asyncAppender.getAppenderCount());

        // Invoke the method under test
        asyncAppender.detachAndStopAllAppenders();

        // Verify that stop() was called exactly once on each mock, in any order
        InOrder inOrder = Mockito.inOrder(mockAppender1, mockAppender2);
        inOrder.verify(mockAppender1).stop();
        inOrder.verify(mockAppender2).stop();

        // After detaching, the async appender should report no attached appenders
        assertFalse(asyncAppender.isAttached(mockAppender1));
        assertFalse(asyncAppender.isAttached(mockAppender2));
        assertEquals(0, asyncAppender.getAppenderCount());
    }
}
