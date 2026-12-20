package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.Iterator;

/**
 * Tests for {@link AppenderAttachableImpl#detachAndStopAllAppenders()}.
 */
public class AppenderAttachableImpl_detachAndStopAllAppenders_6_SBTest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Create the attachable instance (use Object as the generic type)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Create two mock appenders
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = mock(Appender.class);

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Pre‑condition checks: both appenders are attached
        assertTrue(attachable.isAttached(appender1));
        assertTrue(attachable.isAttached(appender2));

        // Invoke the method under test
        attachable.detachAndStopAllAppenders();

        // Verify that stop() was called exactly once on each appender
        verify(appender1, times(1)).stop();
        verify(appender2, times(1)).stop();

        // After detaching, no appenders should remain attached
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        assertFalse("Appender list should be empty after detachAndStopAllAppenders()", it.hasNext());

        // Also, isAttached should return false for both
        assertFalse(attachable.isAttached(appender1));
        assertFalse(attachable.isAttached(appender2));
    }
}
