package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#getAppender(String)}.
 */
public class AppenderAttachableImpl_getAppender_4_STest {

    @Test
    public void testGetAppender() {
        // Arrange: create the attachable and a mock appender
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("testAppender");

        // Act: add the mock appender
        attachable.addAppender(mockAppender);

        // Assert: retrieving by the correct name returns the same instance
        Appender<Object> found = attachable.getAppender("testAppender");
        assertSame("Appender should be found by its name", mockAppender, found);

        // Assert: unknown name yields null
        assertNull("Unknown name should return null", attachable.getAppender("unknown"));

        // Assert: null name yields null (defensive check)
        assertNull("Null name should return null", attachable.getAppender(null));
    }
}
