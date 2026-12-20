package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class LifeCycleManager_register_1_SBDTest {

    @Test
    public void testRegister() throws Exception {
        // Arrange: create a manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Act: register the component
        manager.register(component);

        // Assert: the private 'components' collection now contains the component
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<LifeCycle> components = (Set<LifeCycle>) componentsField.get(manager);

        assertNotNull("components collection should not be null", components);
        assertEquals("components collection should contain exactly one element after registration", 1, components.size());
        assertTrue("registered component should be present in the collection", components.contains(component));
    }
}
