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
        // Create the attachable implementation for a generic Object event type
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders with distinct names
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender1.getName()).thenReturn("app1");

        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender2.getName()).thenReturn("app2");

        // Add both appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Verify both are present before detaching
        assertThat(attachable.getAppender("app1"), is(appender1));
        assertThat(attachable.getAppender("app2"), is(appender2));

        // Detach the first appender by name – should succeed
        boolean removed = attachable.detachAppender("app1");
        assertTrue("Appender 'app1' should be detached", removed);

        // After removal, 'app1' must no longer be reachable, but 'app2' must remain
        assertNull("Appender 'app1' should no longer be attached", attachable.getAppender("app1"));
        assertThat("Appender 'app2' should still be attached", attachable.getAppender("app2"), is(appender2));

        // Attempt to detach a non‑existent appender – should return false
        boolean notRemoved = attachable.detachAppender("nonexistent");
        assertFalse("Detaching a non‑existent appender should return false", notRemoved);
    }
}
