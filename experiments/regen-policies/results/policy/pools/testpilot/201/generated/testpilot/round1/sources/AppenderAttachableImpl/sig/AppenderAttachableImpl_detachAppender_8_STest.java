package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_detachAppender_8_STest {

    @Test
    public void testDetachAppender() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender1.getName()).thenReturn("app1");

        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender2.getName()).thenReturn("app2");

        // Act: add both appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Assert: detach an existing appender by name
        boolean removed = attachable.detachAppender("app1");
        assertTrue("Appender with name 'app1' should be detached", removed);
        assertNull("Appender 'app1' should no longer be present", attachable.getAppender("app1"));
        assertSame("Appender 'app2' should still be present", appender2, attachable.getAppender("app2"));

        // Assert: attempting to detach a non‑existent appender returns false
        boolean notRemoved = attachable.detachAppender("nonexistent");
        assertFalse("Detaching a non‑existent appender should return false", notRemoved);
    }
}
