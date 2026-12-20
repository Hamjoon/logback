package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#register(LifeCycle)}.
 */
public class ContextBase_register_21_SBTest {

    @Test
    public void testRegister() {
        // Arrange: create a mock LifeCycleManager and a ContextBase that returns it.
        final LifeCycleManager mockManager = Mockito.mock(LifeCycleManager.class);
        ContextBase context = new ContextBase() {
            @Override
            public LifeCycleManager getLifeCycleManager() {
                return mockManager;
            }
        };

        // Arrange: create a mock LifeCycle component.
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Act: invoke the method under test.
        context.register(component);

        // Assert: verify that the LifeCycleManager's register method was called exactly once with the component.
        Mockito.verify(mockManager, Mockito.times(1)).register(component);
    }
}
