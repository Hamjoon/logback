package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(String)}.
 */
public class AppenderAttachableImpl_detachAppender_8_SBTest {

    @Test
    public void testDetachAppender() {
        // Create the attachable implementation (use Object as the generic type)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock an appender with a known name
        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender.getName()).thenReturn("myAppender");

        // Add the mock appender to the attachable
        attachable.addAppender(appender);

        // 1. Detach using the correct name – should succeed and return true
        assertTrue("Appender should be detached successfully", attachable.detachAppender("myAppender"));

        // 2. Trying to detach the same appender again – should fail (already removed)
        assertFalse("Detaching a non‑existent appender should return false", attachable.detachAppender("myAppender"));

        // 3. Detach with a null name – should return false
        assertFalse("Detaching with null name should return false", attachable.detachAppender((String) null));

        // 4. Detach with a name that was never added – should return false
        assertFalse("Detaching an unknown appender should return false", attachable.detachAppender("unknown"));
    }
}
