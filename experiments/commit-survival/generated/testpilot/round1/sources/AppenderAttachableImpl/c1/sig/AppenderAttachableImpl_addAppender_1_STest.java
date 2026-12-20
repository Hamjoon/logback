package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AppenderAttachableImpl#addAppender(Appender)}.
 */
public class AppenderAttachableImpl_addAppender_1_STest {

    @Test
    public void testAddAppender() throws Exception {
        // Arrange: create the attachable and a mock appender
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("testAppender");

        // Act: add the appender once
        attachable.addAppender(mockAppender);

        // Assert: the appender can be retrieved by name
        assertThat(attachable.getAppender("testAppender"), sameInstance(mockAppender));

        // Act: add the same appender a second time (should be ignored)
        attachable.addAppender(mockAppender);

        // Use reflection to inspect the internal list size – it must be 1, not 2
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Appender<Object>> internalList =
                (COWArrayList<Appender<Object>>) listField.get(attachable);

        // Verify that duplicate addition did not increase the list size
        assertEquals(1, internalList.size());
    }
}
