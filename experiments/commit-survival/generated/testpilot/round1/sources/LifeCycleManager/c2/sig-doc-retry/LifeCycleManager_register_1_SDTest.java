package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LifeCycleManager_register_1_SDTest {

    @Test
    public void testRegisterStartsComponentWhenManagerAlreadyStarted() {
        // Arrange: create a LifeCycleManager and start it
        LifeCycleManager manager = new LifeCycleManager();
        manager.start();

        // Create a mock LifeCycle component
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Act: register the component with the already‑started manager
        manager.register(component);

        // Assert: the manager should have started the component immediately
        Mockito.verify(component, Mockito.times(1)).start();
    }
}
