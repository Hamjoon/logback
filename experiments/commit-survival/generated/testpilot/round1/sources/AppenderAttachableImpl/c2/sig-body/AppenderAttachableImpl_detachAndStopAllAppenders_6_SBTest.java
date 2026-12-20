package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_detachAndStopAllAppenders_6_SBTest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Arrange: create an attachable and two mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Pre‑condition: the attachable must contain the two appenders
        assertTrue(attachable.iteratorForAppenders().hasNext());

        // Act: detach and stop all appenders
        attachable.detachAndStopAllAppenders();

        // Assert: each appender's stop() method was invoked exactly once
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // Assert: the internal appender list is now empty
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }
}
