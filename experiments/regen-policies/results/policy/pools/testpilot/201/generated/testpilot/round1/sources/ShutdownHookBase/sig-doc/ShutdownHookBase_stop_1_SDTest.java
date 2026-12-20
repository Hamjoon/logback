package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

public class ShutdownHookBase_stop_1_SDTest {

    // Subclass to expose the protected stop() method
    static class TestHook extends ShutdownHookBase {
        void invokeStop() {
            super.stop();
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a mock Context and attach it to the hook
        Context mockContext = Mockito.mock(Context.class);
        TestHook hook = new TestHook();
        hook.setContext(mockContext);

        // Act: invoke the protected stop() method via the subclass
        hook.invokeStop();

        // Assert: verify that the context's stop() method was called exactly once
        Mockito.verify(mockContext, Mockito.times(1)).stop();
    }
}
