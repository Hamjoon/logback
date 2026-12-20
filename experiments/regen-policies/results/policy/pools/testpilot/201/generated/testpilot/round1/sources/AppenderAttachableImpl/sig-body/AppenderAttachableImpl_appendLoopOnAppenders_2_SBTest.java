package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderAttachableImpl_appendLoopOnAppenders_2_SBTest {

    @Test
    public void testAppendLoopOnAppenders() {
        // Arrange: create an attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = mock(Appender.class);

        // Add the mock appenders to the attachable
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Act: invoke the method under test
        String event = "test-event";
        int result = attachable.appendLoopOnAppenders(event);

        // Assert: each appender should have received exactly one doAppend call
        verify(appender1, times(1)).doAppend(event);
        verify(appender2, times(1)).doAppend(event);
        // No other interactions should have occurred
        verifyNoMoreInteractions(appender1, appender2);

        // The returned size should equal the number of attached appenders
        assertEquals(2, result);
    }
}
