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
        // Arrange: create the attachable and two mock appenders with distinct names
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender1.getName()).thenReturn("app1");

        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender2.getName()).thenReturn("app2");

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Act & Assert: existing name returns the correct appender
        Appender<Object> found = attachable.getAppender("app1");
        assertSame("Appender with name 'app1' should be returned", appender1, found);

        // Act & Assert: unknown name returns null
        assertNull("Unknown appender name should yield null", attachable.getAppender("nonexistent"));
    }
}
