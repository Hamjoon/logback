package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderTracker_buildComponent_2_STest {

    @Test
    public void testBuildComponent() throws Exception {
        // Arrange: create a mock Context and an AppenderTracker instance (raw type to avoid generic issues)
        Context mockContext = Mockito.mock(Context.class);
        AppenderTracker tracker = new AppenderTracker();

        // Use reflection to set the context (setContext is defined in ContextAwareBase)
        Method setContextMethod = ContextAwareBase.class.getDeclaredMethod("setContext", Context.class);
        setContextMethod.setAccessible(true);
        setContextMethod.invoke(tracker, mockContext);

        // Act: invoke the protected buildComponent method via reflection
        Method buildComponentMethod = AppenderTracker.class.getDeclaredMethod("buildComponent", String.class);
        buildComponentMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) buildComponentMethod.invoke(tracker, "myKey");

        // Assert: the returned appender should be a NOPAppender with the correct name,
        // the supplied context, and it must be started.
        assertNotNull("Appender should not be null", appender);
        assertTrue("Appender should be an instance of NOPAppender", appender instanceof NOPAppender);
        assertEquals("Appender name should match the key", "myKey", appender.getName());
        assertSame("Appender context should be the mock context", mockContext, appender.getContext());
        assertTrue("Appender should be started", appender.isStarted());
    }
}
