package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LifeCycleManagerBase;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_register_22_SBTest {

    @Test
    public void testRegister() {
        // Arrange: create mocks for LifeCycleManagerBase and LifeCycle component
        LifeCycleManagerBase mockManager = mock(LifeCycleManagerBase.class);
        LifeCycle mockComponent = mock(LifeCycle.class);

        // Spy on a real ContextBase instance and stub getLifeCycleManager()
        ContextBase context = spy(new ContextBase());
        doReturn(mockManager).when(context).getLifeCycleManager();

        // Act: invoke the method under test
        context.register(mockComponent);

        // Assert: verify that the manager's register method was called exactly once with the component
        verify(mockManager, times(1)).register(mockComponent);
        // No other interactions should have occurred with the manager
        verifyNoMoreInteractions(mockManager);
    }
}
