package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ShutdownHookBase_stop_1_SDTest {

    @Test
    public void testStop() {
        // Arrange: create a spy ContextBase (which implements Context and provides stop())
        ContextBase realContext = new ContextBase();
        Context spyContext = Mockito.spy(realContext);
        ShutdownHookBase hook = new ShutdownHookBase() {
            @Override
            public void run() {
                // no‑op for the purpose of this test
            }
        };
        hook.setContext(spyContext);

        // Act: invoke stop() the first time
        hook.stop();

        // Assert: the context's stop() should have been called exactly once
        Mockito.verify(spyContext, Mockito.times(1)).stop();

        // Act: invoke stop() a second time
        hook.stop();

        // Assert: the context's stop() should still have been called only once (idempotent)
        Mockito.verify(spyContext, Mockito.times(1)).stop();
    }
}
