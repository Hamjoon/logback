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
        // Arrange: create an attachable and a mock appender
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("mockAppender");

        // Act & Assert: detaching a null appender must return false
        assertFalse("Detaching null should return false",
                attachable.detachAppender((Appender<String>) null));

        // Attach the mock appender
        attachable.addAppender(mockAppender);
        // Verify that the appender can be retrieved by name
        assertNotNull("Appender should be attached", attachable.getAppender("mockAppender"));

        // Detach the attached appender – should succeed and return true
        assertTrue("Detaching an attached appender should return true",
                attachable.detachAppender(mockAppender));
        // After detachment the appender should no longer be reachable
        assertNull("Appender should no longer be attached after detachment",
                attachable.getAppender("mockAppender"));

        // Detaching the same appender again should return false (it is no longer present)
        assertFalse("Detaching an already detached appender should return false",
                attachable.detachAppender(mockAppender));
    }
}
