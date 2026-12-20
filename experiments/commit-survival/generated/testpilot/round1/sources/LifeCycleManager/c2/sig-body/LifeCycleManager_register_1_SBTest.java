package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class LifeCycleManager_register_1_SBTest {

    @Test
    public void testRegister() throws Exception {
        // Arrange: create a manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Act: register the component
        manager.register(component);

        // Assert: the internal 'components' collection now contains the component
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        Object fieldValue = componentsField.get(manager);
        assertTrue("components field should be a List", fieldValue instanceof List);

        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) fieldValue;
        assertEquals("Exactly one component should have been registered", 1, components.size());
        assertSame("The registered component should be the same instance that was passed", component, components.get(0));
    }
}
