package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.Iterator;

/**
 * Tests for {@link AppenderAttachableImpl#detachAndStopAllAppenders()}.
 */
public class AppenderAttachableImpl_detachAndStopAllAppenders_6_SBDTest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> appender1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = mock(Appender.class);

        // The AppenderAttachableImpl implementation checks the appender name,
        // so we stub getName() to return distinct non‑null values.
        when(appender1.getName()).thenReturn("appender1");
        when(appender2.getName()).thenReturn("appender2");

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Pre‑condition checks
        assertTrue(attachable.isAttached(appender1));
        assertTrue(attachable.isAttached(appender2));
        Iterator<Appender<String>> itBefore = attachable.iteratorForAppenders();
        assertTrue(itBefore.hasNext());

        // Act: detach and stop all appenders
        attachable.detachAndStopAllAppenders();

        // Assert: each appender's stop() method was invoked exactly once
        verify(appender1, times(1)).stop();
        verify(appender2, times(1)).stop();

        // Assert: the internal list of appenders is now empty
        Iterator<Appender<String>> itAfter = attachable.iteratorForAppenders();
        assertFalse("Appender list should be empty after detachAndStopAllAppenders()", itAfter.hasNext());

        // Also verify that isAttached returns false for both
        assertFalse(attachable.isAttached(appender1));
        assertFalse(attachable.isAttached(appender2));
    }
}
