package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#appendLoopOnAppenders(Object)}.
 */
public class AppenderAttachableImpl_appendLoopOnAppenders_2_STest {

    @Test
    public void testAppendLoopOnAppenders() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> goodAppender = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> badAppender = (Appender<String>) Mockito.mock(Appender.class);

        // goodAppender does nothing (i.e., succeeds)
        // badAppender throws an exception when doAppend is called
        Mockito.doThrow(new RuntimeException("boom")).when(badAppender).doAppend(Mockito.anyString());

        // Attach both appenders
        attachable.addAppender(goodAppender);
        attachable.addAppender(badAppender);

        // Act: invoke the method under test
        int appendedCount = attachable.appendLoopOnAppenders("test-message");

        // Assert: both appenders were invoked
        Mockito.verify(goodAppender, Mockito.times(1)).doAppend("test-message");
        Mockito.verify(badAppender, Mockito.times(1)).doAppend("test-message");

        // The method should return the number of successful appends (only the good one)
        assertEquals("Only the successful appender should be counted", 1, appendedCount);
    }
}
