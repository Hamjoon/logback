package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAndStopAllAppenders()}.
 */
public class AppenderAttachableImpl_detachAndStopAllAppenders_6_SBTest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);
        assertEquals("Pre‑condition: two appenders should be attached", 2, attachable.getAppenderCount());

        // Act: detach and stop all appenders
        attachable.detachAndStopAllAppenders();

        // Assert: each appender's stop() method was invoked exactly once
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // The internal list must be cleared
        assertEquals("All appenders should have been removed", 0, attachable.getAppenderCount());
        assertFalse(attachable.isAttached(appender1));
        assertFalse(attachable.isAttached(appender2));

        // Calling the method again on an empty attachable must be a no‑op and must not invoke stop() again
        attachable.detachAndStopAllAppenders();
        Mockito.verifyNoMoreInteractions(appender1, appender2);
    }
}
