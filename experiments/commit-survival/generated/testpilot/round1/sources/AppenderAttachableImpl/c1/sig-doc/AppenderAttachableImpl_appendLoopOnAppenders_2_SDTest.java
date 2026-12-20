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
        Appender<String> goodAppender = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> badAppender = (Appender<String>) Mockito.mock(Appender.class);

        // good appender does nothing (i.e., succeeds)
        Mockito.doNothing().when(goodAppender).doAppend("test-event");
        // bad appender throws an exception when doAppend is called
        Mockito.doThrow(new RuntimeException("boom")).when(badAppender).doAppend("test-event");

        // Attach both appenders
        attachable.addAppender(badAppender);
        attachable.addAppender(goodAppender);

        // Act: invoke the method under test
        int appendedCount = attachable.appendLoopOnAppenders("test-event");

        // Assert:
        // - The method should have attempted to call doAppend on both appenders
        Mockito.verify(badAppender).doAppend("test-event");
        Mockito.verify(goodAppender).doAppend("test-event");
        // - Only the successful appender contributes to the returned count
        assertEquals("Only the successful appender should be counted", 1, appendedCount);
    }
}
