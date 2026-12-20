package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.AppenderTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code buildComponent(String)} method of {@link AppenderTracker}.
 * The test verifies that when the {@link AppenderFactory} successfully creates an appender,
 * the same instance is returned by {@code buildComponent}.
 */
public class AppenderTracker_buildComponent_2_SBTest {

    @Test
    public void testBuildComponent() throws JoranException {
        // Arrange
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = Mockito.mock(AppenderFactory.class);
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        Context mockContext = Mockito.mock(Context.class);

        // The factory should return the mock appender for the given key.
        Mockito.when(mockFactory.buildAppender(mockContext, "testKey")).thenReturn(mockAppender);

        // In the version of Logback used for this test the AppenderTracker constructor
        // requires both the factory and the context.  Passing both eliminates the need
        // for a separate setContext call (which is not public in this API).
        AppenderTracker<Object> tracker = new AppenderTracker<>(mockFactory, mockContext);

        // Act
        Appender<Object> result = tracker.buildComponent("testKey");

        // Assert
        assertSame(
                "The tracker should return the appender produced by the factory",
                mockAppender,
                result
        );
        // Ensure that a NOPAppender is not returned in the successful case.
        assertFalse("Result should not be a NOPAppender", result instanceof NOPAppender);
    }
}
