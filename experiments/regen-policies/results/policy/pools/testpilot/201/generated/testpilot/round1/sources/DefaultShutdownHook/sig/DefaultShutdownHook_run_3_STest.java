package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class DefaultShutdownHook_run_3_STest {

    @Test
    public void testRun() {
        // Arrange: create a mock Context and a short timeout
        Context mockContext = mock(Context.class);
        Duration timeout = Duration.buildByMilliseconds(10);

        // The hook should invoke Context.stop() exactly once, even if run() is called multiple times
        DefaultShutdownHook hook = new DefaultShutdownHook(mockContext, timeout);

        // Act: first invocation
        hook.run();

        // Assert: stop() was called once
        verify(mockContext, times(1)).stop();

        // Act: second invocation (should be a no‑op)
        hook.run();

        // Assert: still only one invocation of stop()
        verify(mockContext, times(1)).stop();
    }
}
