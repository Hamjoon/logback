package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#register(LifeCycle)}.
 *
 * The contract of {@code register} is that the supplied {@link LifeCycle}
 * component is remembered by the {@link ContextBase} and will be stopped
 * when the context itself is stopped.  The method must not start the
 * component nor throw an exception when a {@code null} component is passed.
 */
public class ContextBase_register_21_STest {

    @Test
    public void testRegister() {
        // Arrange: create a fresh context and a mock LifeCycle component.
        ContextBase context = new ContextBase();
        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);

        // Act: register the mock component with the context.
        context.register(mockComponent);

        // Assert 1: registering must not start the component automatically.
        Mockito.verify(mockComponent, Mockito.never()).start();

        // The context must be started before it can be stopped; otherwise
        // stop() returns early and does not invoke stop() on registered components.
        context.start();

        // Act 2: stop the context – this should stop all registered components.
        context.stop();

        // Assert 2: the mock component's stop() method must have been invoked exactly once.
        Mockito.verify(mockComponent, Mockito.times(1)).stop();
    }
}
