package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Iterator;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(Appender)}.
 */
public class AppenderAttachableImpl_detachAppender_7_SDTest {

    @Test
    public void testDetachAppender() {
        // Create the attachable implementation for a concrete type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock an appender and give it a deterministic name
        @SuppressWarnings("unchecked")
        Appender<String> appender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(appender.getName()).thenReturn("first");

        // Add the mocked appender
        attachable.addAppender(appender);
        assertTrue("Appender should be attached after addAppender", attachable.isAttached(appender));

        // Detach the same appender – should succeed and return true
        boolean detached = attachable.detachAppender(appender);
        assertTrue("detachAppender should return true when the appender is present", detached);
        assertFalse("Appender should no longer be attached after successful detach", attachable.isAttached(appender));

        // The internal iterator should now be empty
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertFalse("No appenders should remain after detach", it.hasNext());

        // Attempt to detach an appender that was never attached – should return false
        @SuppressWarnings("unchecked")
        Appender<String> unknownAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(unknownAppender.getName()).thenReturn("unknown");
        boolean notDetached = attachable.detachAppender(unknownAppender);
        assertFalse("detachAppender should return false when the appender is not attached", notDetached);
    }
}
