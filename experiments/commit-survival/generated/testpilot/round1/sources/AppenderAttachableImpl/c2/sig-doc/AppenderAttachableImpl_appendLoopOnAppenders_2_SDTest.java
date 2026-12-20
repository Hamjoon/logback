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
        // Arrange: create an attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        String event = "test-event";

        // Act: invoke the method under test
        int appendedCount = attachable.appendLoopOnAppenders(event);

        // Assert: both appenders received the event and the count is correct
        assertEquals("Both appenders should have been invoked", 2, appendedCount);
        Mockito.verify(appender1).doAppend(event);
        Mockito.verify(appender2).doAppend(event);
    }
}
