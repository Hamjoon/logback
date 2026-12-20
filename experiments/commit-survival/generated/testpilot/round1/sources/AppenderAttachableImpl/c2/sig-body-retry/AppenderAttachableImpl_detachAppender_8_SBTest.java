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
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // -----------------------------------------------------------------
        // 1. Detach when the appender exists
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // add the mock appender
        attachable.addAppender(mockAppender);

        // detach by name – should succeed
        boolean firstDetach = attachable.detachAppender("myAppender");
        assertTrue("Existing appender should be detached", firstDetach);

        // after removal the appender should no longer be reachable
        assertNull("Appender should no longer be present after detach",
                attachable.getAppender("myAppender"));

        // -----------------------------------------------------------------
        // 2. Detach the same name again – should fail
        // -----------------------------------------------------------------
        boolean secondDetach = attachable.detachAppender("myAppender");
        assertFalse("Detaching a non‑existent appender should return false", secondDetach);

        // -----------------------------------------------------------------
        // 3. Detach with a null name – should fail
        // -----------------------------------------------------------------
        boolean nullNameDetach = attachable.detachAppender((String) null);
        assertFalse("Detaching with null name should return false", nullNameDetach);

        // -----------------------------------------------------------------
        // 4. Detach a name that was never added – should fail
        // -----------------------------------------------------------------
        boolean unknownDetach = attachable.detachAppender("unknown");
        assertFalse("Detaching an unknown appender should return false", unknownDetach);
    }
}
