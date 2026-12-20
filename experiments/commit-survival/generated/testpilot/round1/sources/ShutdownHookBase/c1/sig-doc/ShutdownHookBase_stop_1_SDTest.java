package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ShutdownHookBase_stop_1_SDTest {

    @Test
    public void testStop() {
        // Arrange: create a mock Context and a concrete instance of ShutdownHookBase
        Context mockContext = Mockito.mock(Context.class);
        ShutdownHookBase hook = new ShutdownHookBase() { };
        hook.setContext(mockContext);

        // Act: invoke stop() the first time
        hook.stop();

        // Assert: the context's stop() should have been called exactly once
        Mockito.verify(mockContext, Mockito.times(1)).stop();

        // Act: invoke stop() a second time
        hook.stop();

        // Assert: the context's stop() should still have been called only once (idempotent)
        Mockito.verify(mockContext, Mockito.times(1)).stop();
    }
}
