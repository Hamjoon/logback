package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(String)}.
 */
public class AppenderAttachableImpl_detachAppender_8_STest {

    @Test
    public void testDetachAppender() {
        // Arrange: create an attachable and a mock appender with a known name
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Act: add the appender and verify it is attached
        attachable.addAppender(mockAppender);
        assertTrue("Appender should be attached after addAppender()", attachable.isAttached(mockAppender));

        // Detach using the correct name
        boolean firstDetachResult = attachable.detachAppender("myAppender");
        assertTrue("detachAppender(String) should return true for an existing appender", firstDetachResult);
        assertFalse("Appender should no longer be attached after successful detach", attachable.isAttached(mockAppender));

        // Detach using a name that does not exist
        boolean secondDetachResult = attachable.detachAppender("nonexistent");
        assertFalse("detachAppender(String) should return false when no appender with the given name exists", secondDetachResult);
    }
}
