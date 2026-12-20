package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#appendLoopOnAppenders(Object)}.
 */
public class AppenderAttachableImpl_appendLoopOnAppenders_2_STest {

    @Test
    public void testAppendLoopOnAppenders() {
        // Create an attachable instance with no appenders attached.
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Verify that the method returns 0 when there are no appenders.
        int emptyCount = attachable.appendLoopOnAppenders("empty");
        assertEquals("Expected count of 0 when no appenders are attached", 0, emptyCount);

        // Create mock appenders.
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender1 = Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender2 = Mockito.mock(Appender.class);

        // Attach the mock appenders.
        attachable.addAppender(mockAppender1);
        attachable.addAppender(mockAppender2);

        // Invoke the method under test.
        String event = "test-event";
        int count = attachable.appendLoopOnAppenders(event);

        // Verify that the method reports the correct number of appenders.
        assertEquals("Expected count of 2 after adding two appenders", 2, count);

        // Verify that each appender received exactly one call to doAppend with the correct argument.
        Mockito.verify(mockAppender1).doAppend(event);
        Mockito.verify(mockAppender2).doAppend(event);

        // Ensure no other interactions occurred.
        Mockito.verifyNoMoreInteractions(mockAppender1, mockAppender2);
    }
}
