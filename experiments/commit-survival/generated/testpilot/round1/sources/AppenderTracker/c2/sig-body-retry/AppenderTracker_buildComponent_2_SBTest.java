package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderTracker_buildComponent_2_SBTest {

    @Test
    public void testBuildComponent() throws Exception {
        // -----------------------------------------------------------------
        // Mocks
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = Mockito.mock(AppenderFactory.class);
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);

        // -----------------------------------------------------------------
        // Spy on the tracker – we need a ContextAwareImpl because
        // AppenderTracker's constructor requires a ContextAware argument.
        // -----------------------------------------------------------------
        ContextAwareImpl ca = new ContextAwareImpl(mockContext);
        @SuppressWarnings("unchecked")
        AppenderTracker<Object> tracker = Mockito.spy(new AppenderTracker<>(ca));
        tracker.setAppenderFactory(mockFactory);

        // -----------------------------------------------------------------
        // 1) Factory returns a real appender – should be returned unchanged
        // -----------------------------------------------------------------
        Mockito.when(mockFactory.buildAppender(mockContext, "key1")).thenReturn(mockAppender);
        Appender<Object> result1 = tracker.buildComponent("key1");
        assertSame("When factory returns an appender it must be returned directly",
                mockAppender, result1);

        // -----------------------------------------------------------------
        // 2) Factory throws JoranException – error should be logged and NOPAppender returned
        // -----------------------------------------------------------------
        Mockito.doThrow(new JoranException("boom"))
               .when(mockFactory).buildAppender(mockContext, "key2");
        Appender<Object> result2 = tracker.buildComponent("key2");
        assertThat("When factory throws, a NOPAppender must be returned",
                result2, instanceOf(NOPAppender.class));
        // verify that an error was recorded containing the discriminating key
        Mockito.verify(tracker).addError(Mockito.matches(".*\\[key2\\].*"));

        // -----------------------------------------------------------------
        // 3) Factory returns null – NOPAppender must be used as fallback
        // -----------------------------------------------------------------
        Mockito.when(mockFactory.buildAppender(mockContext, "key3")).thenReturn(null);
        Appender<Object> result3 = tracker.buildComponent("key3");
        assertThat("When factory returns null, a NOPAppender must be returned",
                result3, instanceOf(NOPAppender.class));
    }
}
