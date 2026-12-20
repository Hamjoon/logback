package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultShutdownHook#run()}.
 */
public class DefaultShutdownHook_run_3_STest {

    @Test
    public void testRun() {
        // Arrange: create a mock Context that will be passed to the hook.
        Context mockContext = Mockito.mock(Context.class);

        // The DefaultShutdownHook should invoke stop() on the supplied context when run().
        DefaultShutdownHook hook = new DefaultShutdownHook(mockContext);

        // Act: execute the shutdown hook.
        hook.run();

        // Assert: verify that the context's stop() method was called exactly once.
        Mockito.verify(mockContext, Mockito.times(1)).stop();
    }
}
