package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderTracker#isComponentStale(Appender)}.
 */
public class AppenderTracker_isComponentStale_3_SBTest {

    @Test
    public void testIsComponentStale() {
        // Arrange: create a tracker. In recent Logback versions the constructor
        // expects an {@link AppenderFactory} rather than a simple name.
        Context context = new ContextBase();

        @SuppressWarnings("unchecked")
        AppenderFactory<Object> factory = (AppenderFactory<Object>) Mockito.mock(AppenderFactory.class);
        // The factory is not used by the logic we are testing, but we need a
        // non‑null instance to satisfy the constructor.
        Mockito.when(factory.buildAppender(Mockito.anyString(), Mockito.any(Context.class)))
               .thenReturn(null);

        AppenderTracker<Object> tracker = new AppenderTracker<>(context, factory);

        // Appender that reports it is started → should NOT be stale.
        @SuppressWarnings("unchecked")
        Appender<Object> startedAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(startedAppender.isStarted()).thenReturn(true);

        // Appender that reports it is NOT started → should be stale.
        @SuppressWarnings("unchecked")
        Appender<Object> stoppedAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(stoppedAppender.isStarted()).thenReturn(false);

        // Act & Assert
        assertFalse("A started appender must not be considered stale",
                tracker.isComponentStale(startedAppender));

        assertTrue("A non‑started appender must be considered stale",
                tracker.isComponentStale(stoppedAppender));
    }
}
