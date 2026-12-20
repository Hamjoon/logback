package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderAttachableImpl_appendLoopOnAppenders_2_SBTest {

    @Test
    public void testAppendLoopOnAppenders() {
        // Prepare an attachable with two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender1 = (Appender<String>) mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender2 = (Appender<String>) mock(Appender.class);
        attachable.addAppender(mockAppender1);
        attachable.addAppender(mockAppender2);

        String event = "sample-event";

        // Invoke the method under test
        int appendedCount = attachable.appendLoopOnAppenders(event);

        // Verify that the method reports the correct number of invocations
        assertEquals(2, appendedCount);

        // Verify that each mock appender received exactly one call with the correct event
        verify(mockAppender1, times(1)).doAppend(event);
        verify(mockAppender2, times(1)).doAppend(event);
        verifyNoMoreInteractions(mockAppender1, mockAppender2);

        // Also verify the behaviour when no appenders are attached
        AppenderAttachableImpl<String> emptyAttachable = new AppenderAttachableImpl<>();
        int emptyCount = emptyAttachable.appendLoopOnAppenders(event);
        assertEquals(0, emptyCount);
    }
}
