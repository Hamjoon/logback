package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderTracker_buildComponent_2_STest {

    @Test
    public void testBuildComponent() {
        // Arrange: create a context
        Context context = new ContextBase();

        // Create a simple AppenderFactory that builds a started NOPAppender
        AppenderFactory<Object> factory = new AppenderFactory<Object>() {
            @Override
            public Appender<Object> buildAppender(Context ctx, String name) {
                NOPAppender<Object> appender = new NOPAppender<>();
                appender.setContext(ctx);
                appender.setName(name);
                appender.start();               // make sure it is started
                return appender;
            }
        };

        // Create a concrete subclass that exposes the protected buildComponent method
        AppenderTracker<Object> tracker = new AppenderTracker<Object>(context, factory) {
            @Override
            public Appender<Object> buildComponent(String key) {
                // delegate to the original protected implementation
                return super.buildComponent(key);
            }
        };

        String key = "myTestAppender";

        // Act: invoke the method under test
        Appender<Object> appender = tracker.buildComponent(key);

        // Assert: the returned appender should be a started NOPAppender with the correct name and context
        assertNotNull("Appender should not be null", appender);
        assertTrue("Appender should be an instance of NOPAppender", appender instanceof NOPAppender);
        assertEquals("Appender name should match the key", key, appender.getName());
        assertSame("Appender context should be the same as the tracker context", context, appender.getContext());
        assertTrue("NOPAppender should be started", ((NOPAppender<?>) appender).isStarted());
    }
}
