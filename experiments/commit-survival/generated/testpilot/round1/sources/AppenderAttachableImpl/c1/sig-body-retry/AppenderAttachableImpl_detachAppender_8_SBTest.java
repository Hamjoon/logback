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

        // Mock two appenders with distinct names
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender1.getName()).thenReturn("first");

        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender2.getName()).thenReturn("second");

        // Attach both appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Detach an existing appender – should return true
        assertTrue("Existing appender should be detached", attachable.detachAppender("first"));

        // The same appender is no longer present – subsequent detach should return false
        assertFalse("Already detached appender should not be removed again", attachable.detachAppender("first"));

        // Detach a non‑existent name – should return false
        assertFalse("Non‑existent appender name should not be detached", attachable.detachAppender("unknown"));

        // Null name – should return false (cast to String to avoid overload ambiguity)
        assertFalse("Null name should not be detached", attachable.detachAppender((String) null));

        // The second appender is still attached – detach should succeed
        assertTrue("Second appender should still be detachable", attachable.detachAppender("second"));
    }
}
