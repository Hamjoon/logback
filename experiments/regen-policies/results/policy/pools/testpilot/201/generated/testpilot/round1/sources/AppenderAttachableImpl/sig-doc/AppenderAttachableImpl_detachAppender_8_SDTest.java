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
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        Mockito.when(appender1.getName()).thenReturn("app1");
        Mockito.when(appender2.getName()).thenReturn("app2");

        // Add both appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Act: detach the first appender by name
        boolean removed = attachable.detachAppender("app1");

        // Assert: the method reports successful removal
        assertTrue("detachAppender should return true for an existing appender", removed);
        // The removed appender is no longer reachable
        assertNull("Appender 'app1' should no longer be attached", attachable.getAppender("app1"));
        // The other appender is still attached
        assertThat("Appender 'app2' should still be attached",
                attachable.getAppender("app2"), is(sameInstance(appender2)));

        // Act: attempt to detach a non‑existent appender
        boolean notRemoved = attachable.detachAppender("nonexistent");

        // Assert: the method reports failure and does not affect existing appenders
        assertFalse("detachAppender should return false when the name is not present", notRemoved);
        assertThat("Appender 'app2' should still be attached after failed detach",
                attachable.getAppender("app2"), is(sameInstance(appender2)));
    }
}
