package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefaultShutdownHook_run_3_STest {

    @Test
    public void testRun() {
        // ------------------------------------------------------------
        // 1. Verify that run() delegates to Context.stop()
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Duration timeout = Duration.buildBySeconds(1); // any non‑null timeout

        DefaultShutdownHook hook = new DefaultShutdownHook(mockContext, timeout);
        hook.run();

        // the mock should have received exactly one stop() call
        Mockito.verify(mockContext, Mockito.times(1)).stop();

        // ------------------------------------------------------------
        // 2. Verify that a null Context does not cause an exception
        // ------------------------------------------------------------
        DefaultShutdownHook hookWithNullContext = new DefaultShutdownHook(null, timeout);
        try {
            hookWithNullContext.run(); // should be a no‑op, not throw
        } catch (Exception e) {
            fail("run() should not throw when Context is null, but threw: " + e);
        }
        // No further verification needed – the absence of an exception is the success condition
    }
}
