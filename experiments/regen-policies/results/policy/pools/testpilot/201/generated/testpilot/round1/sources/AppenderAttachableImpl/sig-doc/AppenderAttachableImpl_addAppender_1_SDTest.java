package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_addAppender_1_SDTest {

    @Test
    public void testAddAppender() throws Exception {
        // Arrange: create the attachable and a mock appender
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Act: add the appender once
        attachable.addAppender(mockAppender);

        // Use reflection to obtain the internal appender list
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Appender<String>> appenderList = (List<Appender<String>>) listField.get(attachable);

        // Assert: the list should contain exactly one element
        assertNotNull("Appender list should not be null after first add", appenderList);
        assertEquals("Appender list size after first add", 1, appenderList.size());
        assertSame("The stored appender should be the one we added", mockAppender, appenderList.get(0));

        // Act: add the same appender again
        attachable.addAppender(mockAppender);

        // Re‑read the list (the same reference is kept, but we read again for clarity)
        @SuppressWarnings("unchecked")
        List<Appender<String>> appenderListAfterDuplicate = (List<Appender<String>>) listField.get(attachable);

        // Assert: size must still be 1 – duplicates are ignored
        assertEquals("Appender list size after adding duplicate", 1, appenderListAfterDuplicate.size());
    }
}
