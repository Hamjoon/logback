package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextBase_register_21_SBTest {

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
