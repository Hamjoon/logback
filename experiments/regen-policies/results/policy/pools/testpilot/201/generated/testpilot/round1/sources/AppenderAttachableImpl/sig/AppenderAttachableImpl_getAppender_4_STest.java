package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#getAppender(String)}.
 */
public class AppenderAttachableImpl_getAppender_4_STest {

    @Test
    public void testGetAppender() {
        // Create the attachable implementation
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // 1. No appender attached yet → should return null
        assertNull("Expected null when no appender is attached", attachable.getAppender("missing"));

        // 2. Attach a mock appender and verify retrieval by name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        attachable.addAppender(mockAppender);

        // Retrieval should return the same instance
        assertThat("Appender should be found by its name",
                attachable.getAppender("myAppender"),
                Matchers.sameInstance(mockAppender));

        // A different name should still yield null
        assertNull("Different name must not return an appender", attachable.getAppender("other"));

        // 3. Detach the appender and ensure it is no longer returned
        attachable.detachAppender(mockAppender);
        assertNull("Appender should be null after detachment", attachable.getAppender("myAppender"));
    }
}
