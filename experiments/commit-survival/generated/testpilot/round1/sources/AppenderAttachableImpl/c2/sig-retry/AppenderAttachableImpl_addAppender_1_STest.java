package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;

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

        // Verify that exactly one appender is stored
        int count = 0;
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals("Appender count should be 1 after first addition", 1, count);

        // Verify that the stored appender is the one we added
        assertSame("The stored appender should be the one we added",
                mockAppender, attachable.getAppender("APP1"));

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
