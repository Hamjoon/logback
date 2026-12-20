package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_addAppender_1_STest {

    @Test
    public void testAddAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock an appender with a deterministic name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("APP1");

        // 1. Normal addition
        attachable.addAppender(mockAppender);
        assertEquals("Appender count should be 1 after first addition", 1, attachable.getAppenderCount());
        assertSame("The stored appender should be the one we added", mockAppender, attachable.getAppender("APP1"));

        // 2. Adding the same appender again must fail
        try {
            attachable.addAppender(mockAppender);
            fail("Adding a duplicate appender should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // 3. Adding a null appender must also fail
        try {
            attachable.addAppender(null);
            fail("Adding a null appender should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
