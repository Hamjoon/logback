package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_register_22_STest {

    @Test
    public void testRegister() {
        // Arrange: create a fresh ContextBase and a mock LifeCycle component
        ContextBase context = new ContextBase();
        LifeCycle mockComponent = mock(LifeCycle.class);

        // Act: register the component and then stop the context
        context.register(mockComponent);
        context.stop();

        // Assert: the component's stop() method should have been invoked exactly once,
        // and its start() method should never have been called by the register/stop flow.
        verify(mockComponent, times(1)).stop();
        verify(mockComponent, never()).start();
    }
}
