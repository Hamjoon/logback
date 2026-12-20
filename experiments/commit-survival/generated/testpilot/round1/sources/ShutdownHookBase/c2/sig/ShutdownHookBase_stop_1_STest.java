package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code stop()} method of {@link ShutdownHookBase}.
 * The method is exercised via a concrete subclass that exposes it as a public method.
 */
public class ShutdownHookBase_stop_1_STest {

    /**
     * Verifies that {@code ShutdownHookBase.stop()} delegates to {@code Context.stop()} exactly once.
     */
    @Test
    public void testStop() {
        // Arrange: create a mock Context and a concrete subclass that exposes stop()
        Context mockContext = Mockito.mock(Context.class);

        class TestHook extends ShutdownHookBase {
            TestHook(Context ctx) {
                setContext(ctx);
            }
            // expose the protected stop() for testing
            void invokeStop() {
                super.stop();
            }
        }

        TestHook hook = new TestHook(mockContext);

        // Act: call the exposed stop method
        hook.invokeStop();

        // Assert: the mock Context's stop() method must have been called exactly once
        Mockito.verify(mockContext, Mockito.times(1)).stop();
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockContext);
    }
}
