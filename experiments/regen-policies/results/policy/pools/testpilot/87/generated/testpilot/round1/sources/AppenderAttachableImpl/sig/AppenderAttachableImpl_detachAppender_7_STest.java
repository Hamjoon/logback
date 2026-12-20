package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(Appender)}.
 */
public class AppenderAttachableImpl_detachAppender_7_STest {

    @Test
    public void testDetachAppender() {
        // Arrange: create the attachable and a mock appender
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("testAppender");

        // Act & Assert: detaching a non‑attached appender should return false
        assertFalse("Detaching before attachment must return false", attachable.detachAppender(mockAppender));

        // Attach the mock appender
        attachable.addAppender(mockAppender);
        // Verify that it is now reachable by name
        assertThat("Appender should be attached", attachable.getAppender("testAppender"), is(sameInstance(mockAppender)));

        // Detach the appender – should succeed and return true
        assertTrue("Detaching an attached appender must return true", attachable.detachAppender(mockAppender));

        // After detachment the appender should no longer be present
        assertNull("Appender should no longer be reachable after detach", attachable.getAppender("testAppender"));

        // Subsequent detach attempts must return false
        assertFalse("Detaching again should return false", attachable.detachAppender(mockAppender));
    }
}
