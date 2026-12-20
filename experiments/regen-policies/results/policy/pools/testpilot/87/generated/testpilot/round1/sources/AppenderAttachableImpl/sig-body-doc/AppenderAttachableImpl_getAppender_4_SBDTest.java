package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_getAppender_4_SBDTest {

    @Test
    public void testGetAppender() {
        // Arrange: create an attachable and a mock appender with a known name
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");
        attachable.addAppender(mockAppender);

        // Act & Assert: existing name returns the appender
        assertSame("Appender should be returned for matching name", mockAppender,
                attachable.getAppender("myAppender"));

        // Act & Assert: unknown name returns null
        assertNull("Null should be returned for unknown name", attachable.getAppender("unknown"));

        // Act & Assert: null name returns null
        assertNull("Null should be returned when name argument is null", attachable.getAppender(null));
    }
}
