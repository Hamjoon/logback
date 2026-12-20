package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#getAppender(String)}.
 */
public class AppenderAttachableImpl_getAppender_4_SBTest {

    @Test
    public void testGetAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // 1. Null name should return null
        assertNull("getAppender(null) must return null", attachable.getAppender(null));

        // 2. Name not present should return null
        assertNull("getAppender on empty list must return null", attachable.getAppender("doesNotExist"));

        // 3. Add a mock appender and verify retrieval by name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        attachable.addAppender(mockAppender);

        // Retrieval with the correct name should return the same instance
        Appender<Object> found = attachable.getAppender("myAppender");
        assertThat("Appender should be found by its name", found, sameInstance(mockAppender));

        // Retrieval with a different name should still return null
        assertNull("Different name must not match existing appender", attachable.getAppender("otherName"));
    }
}
