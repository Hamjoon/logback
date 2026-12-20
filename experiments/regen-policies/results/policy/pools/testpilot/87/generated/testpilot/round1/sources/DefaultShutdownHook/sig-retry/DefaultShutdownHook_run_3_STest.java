package ch.qos.logback.core.hook;

import ch.qos.logback.classic.LoggerContext;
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
        LoggerContext mockContext = Mockito.mock(LoggerContext.class);
        Duration timeout = Duration.buildBySeconds(1); // any non‑null timeout

        // DefaultShutdownHook has a no‑arg constructor; the context and timeout are
        // injected via setters.
        DefaultShutdownHook hook = new DefaultShutdownHook();
        hook.setContext(mockContext);
        hook.setTimeout(timeout);
        hook.run();

        // the mock should have received exactly one stop() call
        Mockito.verify(mockContext, Mockito.times(1)).stop();

        // ------------------------------------------------------------
        // 2. Verify that a null Context does not cause an exception
        // ------------------------------------------------------------
        DefaultShutdownHook hookWithNullContext = new DefaultShutdownHook();
        hookWithNullContext.setContext(null);
        hookWithNullContext.setTimeout(timeout);
        try {
            hookWithNullContext.run(); // should be a no‑op, not throw
        } catch (Exception e) {
            fail("run() should not throw when Context is null, but threw: " + e);
        }
        // No further verification needed – the absence of an exception is the success condition
    }
}
