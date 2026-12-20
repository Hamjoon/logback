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
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void testBuildComponent() throws Exception {
        // Arrange: create a tracker and give it a mock Context
        // Use raw type to avoid generic inference issues
        AppenderTracker tracker = new AppenderTracker();
        Context mockContext = Mockito.mock(Context.class);
        tracker.setContext(mockContext);

        // Act: invoke the protected buildComponent method via reflection
        Method buildComponentMethod = AppenderTracker.class.getDeclaredMethod("buildComponent", String.class);
        buildComponentMethod.setAccessible(true);
        Appender<Object> appender = (Appender<Object>) buildComponentMethod.invoke(tracker, "myTestKey");

        // Assert: a NOPAppender is returned, its name matches the key and its context is set
        assertNotNull("Appender should not be null", appender);
        assertTrue("Appender should be a NOPAppender", appender instanceof NOPAppender);
        assertEquals("Appender name should match the key", "myTestKey", appender.getName());

        // NOPAppender inherits getContext() from ContextAwareBase
        Context appenderContext = ((NOPAppender<Object>) appender).getContext();
        assertSame("Appender context should be the same as the tracker's context", mockContext, appenderContext);
    }
}
