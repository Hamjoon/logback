package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_addAppender_1_SBTest {

    @Test
    public void testAddAppender() throws Exception {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // 1. Verify that a null argument causes IllegalArgumentException
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException for null appender");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 2. Add a mock appender and verify it is attached
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        attachable.addAppender(mockAppender);
        assertTrue("Appender should be attached after first add", attachable.isAttached(mockAppender));

        // 3. Add the same appender again – it should not be added twice
        attachable.addAppender(mockAppender);
        assertTrue("Appender should still be attached after second add", attachable.isAttached(mockAppender));

        // Use reflection to inspect the internal list size
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Appender<Object>> internalList = (List<Appender<Object>>) listField.get(attachable);
        assertEquals("Appender list should contain exactly one element after duplicate add", 1, internalList.size());
    }
}
