package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#appendLoopOnAppenders(Object)}.
 */
public class AppenderAttachableImpl_appendLoopOnAppenders_2_SDTest {

    @Test
    public void testAppendLoopOnAppenders() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Act: invoke the method under test
        String testEvent = "test-event";
        int invokedCount = attachable.appendLoopOnAppenders(testEvent);

        // Assert: the method returns the correct number of invocations
        assertEquals("appendLoopOnAppenders should return the number of attached appenders",
                     2, invokedCount);

        // Verify that each appender received exactly one call with the correct event
        Mockito.verify(appender1).doAppend(testEvent);
        Mockito.verify(appender2).doAppend(testEvent);
        Mockito.verifyNoMoreInteractions(appender1, appender2);
    }
}
