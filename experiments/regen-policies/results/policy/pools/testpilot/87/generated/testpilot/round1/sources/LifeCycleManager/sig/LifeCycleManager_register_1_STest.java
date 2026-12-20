package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class LifeCycleManager_register_1_STest {

    @Test
    public void testRegister() {
        // Create the manager (initially stopped)
        LifeCycleManager manager = new LifeCycleManager();

        // First component: should NOT be started when registered while manager is stopped
        LifeCycle component1 = mock(LifeCycle.class);
        manager.register(component1);
        verify(component1, never()).start();

        // Start the manager: it should start all previously registered components
        manager.start();
        verify(component1, times(1)).start();

        // Second component: manager is already started, so it should be started immediately upon registration
        LifeCycle component2 = mock(LifeCycle.class);
        manager.register(component2);
        verify(component2, times(1)).start();

        // Ensure no extra interactions occurred
        verifyNoMoreInteractions(component1, component2);
    }
}
