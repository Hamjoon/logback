package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#getAppender(String)}.
 */
public class AppenderAttachableImpl_getAppender_4_SDTest {

    @Test
    public void testGetAppender() {
        // Arrange: create an attachable and a mock appender with a known name
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Act: attach the mock appender
        attachable.addAppender(mockAppender);

        // Assert: the appender can be retrieved by its name
        Appender<Object> retrieved = attachable.getAppender("myAppender");
        assertSame("Appender should be returned when the name matches", mockAppender, retrieved);

        // Assert: a non‑existent name yields null
        assertNull("Null should be returned for an unknown appender name",
                attachable.getAppender("unknown"));
    }
}
