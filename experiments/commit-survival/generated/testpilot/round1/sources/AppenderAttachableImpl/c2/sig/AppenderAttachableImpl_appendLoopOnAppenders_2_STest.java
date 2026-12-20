package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_appendLoopOnAppenders_2_STest {

    @Test
    public void testAppendLoopOnAppenders() {
        // Prepare an AppenderAttachableImpl for String events
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Create two mock appenders
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Attach the mock appenders
        attachable.addAppender(mockAppender1);
        attachable.addAppender(mockAppender2);

        // Event to be appended
        String event = "test-event";

        // Invoke the method under test
        int appendedCount = attachable.appendLoopOnAppenders(event);

        // Verify that both mock appenders received the event exactly once
        Mockito.verify(mockAppender1, Mockito.times(1)).doAppend(event);
        Mockito.verify(mockAppender2, Mockito.times(1)).doAppend(event);

        // Verify the returned count matches the number of attached appenders
        assertEquals(2, appendedCount);

        // Also verify the behavior when no appenders are attached
        AppenderAttachableImpl<Integer> emptyAttachable = new AppenderAttachableImpl<>();
        int emptyCount = emptyAttachable.appendLoopOnAppenders(42);
        assertEquals(0, emptyCount);
    }
}
