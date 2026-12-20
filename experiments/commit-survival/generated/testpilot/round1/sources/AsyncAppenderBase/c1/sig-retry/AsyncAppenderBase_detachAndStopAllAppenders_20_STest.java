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
import ch.qos.logback.core.Appender;

/**
 * Test for {@link AsyncAppenderBase#detachAndStopAllAppenders()}.
 */
public class AsyncAppenderBase_detachAndStopAllAppenders_20_STest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Create a concrete AsyncAppenderBase instance (type String) with a no‑op append implementation.
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No operation – we are only interested in the attach/detach behaviour.
            }
        };

        // The AsyncAppenderBase must be started before it can correctly manage its appenders.
        asyncAppender.start();

        // Create two mock appenders.
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Attach the mock appenders.
        asyncAppender.addAppender(mockAppender1);
        asyncAppender.addAppender(mockAppender2);

        // Verify that the appenders are attached before the call.
        assertTrue(asyncAppender.isAttached(mockAppender1));
        assertTrue(asyncAppender.isAttached(mockAppender2));

        // Invoke the method under test.
        asyncAppender.detachAndStopAllAppenders();

        // Each attached appender must have its stop() method called exactly once.
        Mockito.verify(mockAppender1, Mockito.times(1)).stop();
        Mockito.verify(mockAppender2, Mockito.times(1)).stop();

        // After detaching, the async appender should no longer report the appenders as attached.
        assertFalse(asyncAppender.isAttached(mockAppender1));
        assertFalse(asyncAppender.isAttached(mockAppender2));

        // The internal collection of appenders must be empty.
        assertThat(asyncAppender.iteratorForAppenders().hasNext(), Matchers.is(false));
    }
}
