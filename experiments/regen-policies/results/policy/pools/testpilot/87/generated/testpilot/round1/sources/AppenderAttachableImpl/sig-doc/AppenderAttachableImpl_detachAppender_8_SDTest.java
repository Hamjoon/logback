package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(String)}.
 */
public class AppenderAttachableImpl_detachAppender_8_SDTest {

    @Test
    public void testDetachAppender() {
        // Arrange: create an attachable and two mock appenders with distinct names
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender1.getName()).thenReturn("first");

        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender2.getName()).thenReturn("second");

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Pre‑condition checks
        assertNotNull("first appender should be present before detach", attachable.getAppender("first"));
        assertNotNull("second appender should be present before detach", attachable.getAppender("second"));

        // Act: detach the first appender by name
        boolean removed = attachable.detachAppender("first");

        // Assert: the method reports successful removal
        assertTrue("detachAppender should return true for an existing appender", removed);
        // The first appender is no longer attached
        assertNull("first appender should be removed", attachable.getAppender("first"));
        // The second appender remains attached
        assertNotNull("second appender should still be present", attachable.getAppender("second"));

        // Act: attempt to detach a non‑existent appender
        boolean notRemoved = attachable.detachAppender("nonexistent");

        // Assert: the method reports failure and the existing appender list is unchanged
        assertFalse("detachAppender should return false when the name is not found", notRemoved);
        assertNotNull("second appender should still be present after failed detach", attachable.getAppender("second"));
    }
}
