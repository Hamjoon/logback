package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Test that {@code AppenderTracker.processPriorToRemoval} stops the supplied appender.
 *
 * The original test failed because:
 * <ul>
 *   <li>the {@code AppenderTracker} constructor in this version requires a {@code Context}
 *       argument, so the diamond operator could not infer the type arguments;</li>
 *   <li>the public API to register an appender is {@code addAppender(Appender<E>)},
 *       not {@code add(Appender<E>)};</li>
 *   <li>the {@code setContext} method is not part of the public API of {@code AppenderTracker}
 *       in this version, so it must be supplied via the constructor.</li>
 * </ul>
 *
 * This fixed test uses the correct constructor, registers the mock appender with
 * {@code addAppender}, and then invokes the protected {@code processPriorToRemoval}
 * method via reflection, finally verifying that {@code stop()} was called on the appender.
 */
public class AppenderTracker_processPriorToRemoval_1_STest {

    @Test
    public void testProcessPriorToRemoval() throws Exception {
        // Mock a Context – the tracker needs it at construction time.
        Context mockContext = Mockito.mock(Context.class);

        // Create the tracker using the constructor that accepts a Context.
        AppenderTracker<Object> tracker = new AppenderTracker<>(mockContext);

        // Mock an Appender and register it with the tracker.
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        tracker.addAppender(mockAppender);

        // Access the protected method via reflection.
        java.lang.reflect.Method method = AppenderTracker.class
                .getDeclaredMethod("processPriorToRemoval", Appender.class);
        method.setAccessible(true);
        method.invoke(tracker, mockAppender);

        // Verify that the appender was stopped as part of the removal processing.
        Mockito.verify(mockAppender).stop();
    }
}
