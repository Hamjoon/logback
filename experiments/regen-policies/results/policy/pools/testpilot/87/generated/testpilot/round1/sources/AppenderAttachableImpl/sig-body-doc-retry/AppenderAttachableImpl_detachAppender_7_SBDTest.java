package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(Appender)}.
 */
public class AppenderAttachableImpl_detachAppender_7_SBDTest {

    @Test
    public void testDetachAppender() {
        // Arrange: create an attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> attachedAppender = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> nonAttachedAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Add one appender to the attachable
        attachable.addAppender(attachedAppender);

        // Act & Assert: detach the attached appender – should succeed
        assertTrue("Detaching an attached appender must return true", attachable.detachAppender(attachedAppender));

        // The same appender is no longer attached – subsequent detach should fail
        assertFalse("Detaching the same appender again must return false", attachable.detachAppender(attachedAppender));

        // Detaching a null reference must return false
        assertFalse("Detaching null must return false", attachable.detachAppender((Appender<String>) null));

        // Detaching an appender that was never attached must return false
        assertFalse("Detaching a non‑attached appender must return false", attachable.detachAppender(nonAttachedAppender));
    }
}
