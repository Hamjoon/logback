package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderTracker#processPriorToRemoval(Appender)}.
 */
public class AppenderTracker_processPriorToRemoval_1_STest {

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange: create a tracker and a mock appender
        AppenderTracker<String> tracker = new AppenderTracker<String>();
        // a context is required for the tracker to be usable, but the method under test
        // does not depend on it – we just set a dummy one.
        Context dummyContext = Mockito.mock(Context.class);
        tracker.setContext(dummyContext);

        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Act: invoke the protected method (accessible because the test is in the same package)
        tracker.processPriorToRemoval(mockAppender);

        // Assert: the appender's stop() method must have been called exactly once
        Mockito.verify(mockAppender, Mockito.times(1)).stop();

        // Also verify that calling the method with a null argument does not throw
        // and does not interact with any appender.
        try {
            tracker.processPriorToRemoval(null);
        } catch (Exception e) {
            fail("processPriorToRemoval(null) should not throw, but threw: " + e);
        }
    }
}
