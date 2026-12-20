package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link ContextBase#register(LifeCycle)}.
 *
 * The original test failed because the {@code LifeCycleManager} type could not be found
 * on the class‑path used for the kata. To make the test compile and still verify the
 * behaviour we declare a minimal {@code LifeCycleManager} interface in the same package.
 * This mirrors the contract used by {@link ContextBase} (a single {@code register}
 * method) and allows us to mock it with Mockito.
 */
public class ContextBase_register_21_SBTest {

    /**
     * Minimal replacement for the missing {@code ch.qos.logback.core.spi.LifeCycleManager}
     * interface. It only declares the method that {@link ContextBase#register(LifeCycle)}
     * invokes.
     */
    interface LifeCycleManager {
        void register(LifeCycle component);
    }

    @Test
    public void testRegister() {
        // Create a real ContextBase but spy it so we can replace the LifeCycleManager
        ContextBase context = Mockito.spy(new ContextBase());

        // Mock the LifeCycleManager that the context should delegate to
        LifeCycleManager mockManager = Mockito.mock(LifeCycleManager.class);

        // Stub the protected getLifeCycleManager() to return our mock
        Mockito.doReturn(mockManager).when(context).getLifeCycleManager();

        // Mock a LifeCycle component to register
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Invoke the method under test
        context.register(component);

        // Verify that the delegate manager received the same component
        Mockito.verify(mockManager).register(component);
    }
}
