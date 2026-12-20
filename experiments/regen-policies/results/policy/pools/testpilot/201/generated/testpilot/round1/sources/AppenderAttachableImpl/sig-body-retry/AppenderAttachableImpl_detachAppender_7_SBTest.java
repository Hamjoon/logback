package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(Appender)}.
 */
public class AppenderAttachableImpl_detachAppender_7_SBTest {

    @Test
    public void testDetachAppender() {
        // Arrange: create an attachable and a mock appender
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Act & Assert: detaching a null appender must return false
        // Cast null to the Appender type to avoid overload ambiguity with detachAppender(String)
        assertFalse("Detaching null should return false",
                attachable.detachAppender((Appender<String>) null));

        // Act & Assert: detaching an appender that was never added must return false
        assertFalse("Detaching non‑added appender should return false",
                attachable.detachAppender(mockAppender));

        // Add the appender and verify that detach returns true
        attachable.addAppender(mockAppender);
        assertTrue("Detaching a previously added appender should return true",
                attachable.detachAppender(mockAppender));

        // After removal, detaching again must return false
        assertFalse("Detaching the same appender again should return false",
                attachable.detachAppender(mockAppender));
    }
}
