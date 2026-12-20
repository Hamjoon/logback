package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LifeCycleManagerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#register(LifeCycle)}.
 */
public class ContextBase_register_22_SBTest {

    /**
     * Verifies that {@code ContextBase.register(LifeCycle)} delegates the registration
     * to the internal {@link LifeCycleManagerBase}. The test uses a subclass that overrides
     * {@code getLifeCycleManager()} to return a Mockito mock, allowing us to verify the
     * interaction.
     */
    @Test
    public void testRegister() {
        // Arrange: create a ContextBase subclass that returns a mock LifeCycleManagerBase
        class TestContext extends ContextBase {
            private final LifeCycleManagerBase mockManager = Mockito.mock(LifeCycleManagerBase.class);

            @Override
            protected LifeCycleManagerBase getLifeCycleManager() {
                return mockManager;
            }

            LifeCycleManagerBase getMockManager() {
                return mockManager;
            }
        }

        TestContext context = new TestContext();
        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);

        // Act: invoke the method under test
        context.register(mockComponent);

        // Assert: the mock LifeCycleManagerBase should have received exactly one registration call
        Mockito.verify(context.getMockManager(), Mockito.times(1)).register(mockComponent);
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(context.getMockManager());
    }
}
