package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefaultShutdownHook_run_3_STest {

    @Test
    public void testRun() {
        // Arrange: create a real ContextBase and spy it, then a short timeout
        ContextBase realContext = new ContextBase();
        Context spyContext = spy(realContext);
        Duration timeout = Duration.buildByMilliseconds(10);

        // DefaultShutdownHook has a no‑arg constructor; we inject the context and timeout via setters
        DefaultShutdownHook hook = new DefaultShutdownHook();
        hook.setContext(spyContext);
        hook.setTimeout(timeout);

        // Act: first invocation
        hook.run();

        // Assert: stop() was called exactly once
        verify(spyContext, times(1)).stop();

        // Act: second invocation (should be a no‑op)
        hook.run();

        // Assert: still only one invocation of stop()
        verify(spyContext, times(1)).stop();
    }
}
