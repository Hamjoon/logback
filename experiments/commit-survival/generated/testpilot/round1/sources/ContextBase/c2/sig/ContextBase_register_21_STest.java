package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_register_21_STest {

    @Test
    public void testRegister() throws Exception {
        // Arrange: create a fresh ContextBase and a mock LifeCycle component
        ContextBase context = new ContextBase();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Act: register the component
        context.register(component);

        // Assert 1: the component must have received the context via setContext(...)
        verify(component, times(1)).setContext(context);

        // Assert 2: the component must be stored in ContextBase's internal component list.
        // The list is a private field named "componentList" in ContextBase.
        Field listField = ContextBase.class.getDeclaredField("componentList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> componentList = (List<LifeCycle>) listField.get(context);

        assertNotNull("Internal component list should not be null", componentList);
        assertTrue("Component list should contain the registered component", componentList.contains(component));
    }
}
