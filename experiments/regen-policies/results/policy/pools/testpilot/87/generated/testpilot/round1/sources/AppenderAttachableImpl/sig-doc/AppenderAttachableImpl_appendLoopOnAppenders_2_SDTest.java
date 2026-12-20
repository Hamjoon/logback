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
        String event = "test-event";
        int result = attachable.appendLoopOnAppenders(event);

        // Assert: the method should have called doAppend on each appender exactly once
        assertEquals("The method should report the number of appenders invoked", 2, result);
        Mockito.verify(appender1).doAppend(event);
        Mockito.verify(appender2).doAppend(event);
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(appender1, appender2);
    }
}
