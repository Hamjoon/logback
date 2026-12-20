package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderTracker_buildComponent_2_STest {

    @Test
    public void testBuildComponent() throws Exception {
        // Arrange: create a mock Context and an AppenderTracker instance.
        // AppenderTracker has a constructor that accepts a Context, so we use it
        // instead of calling the (non‑existent) setContext method.
        Context mockContext = Mockito.mock(Context.class);
        AppenderTracker<Object> tracker = new AppenderTracker<>(mockContext);

        // Act: invoke the protected buildComponent method via reflection.
        Method buildComponentMethod = AppenderTracker.class
                .getDeclaredMethod("buildComponent", String.class);
        buildComponentMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) buildComponentMethod.invoke(tracker, "myKey");

        // Assert: the returned appender has the expected properties.
        assertNotNull("Appender should not be null", appender);
        assertTrue("Appender should be a NOPAppender", appender instanceof NOPAppender);
        assertEquals("Appender name should match the key", "myKey", appender.getName());
        assertSame("Appender should have the same context as the tracker", mockContext, appender.getContext());
        assertTrue("Appender should be started", appender.isStarted());
    }
}
