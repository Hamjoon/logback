package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertySetter_setContext_1_STest {

    // Simple component that can hold a Context (via ContextAwareBase)
    static class MyComponent extends ContextAwareBase {
        // No extra behaviour needed for the test
    }

    @Test
    public void testSetContext() {
        // ----- Scenario 1: target implements ContextAware (via ContextAwareBase) -----
        // Create a mock Context
        Context mockContext = mock(Context.class);

        // Create a component that can receive a Context
        MyComponent component = new MyComponent();

        // Verify that initially the component has no context
        assertNull(component.getContext());

        // Create PropertySetter for the component and set the context
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, component);
        setter.setContext(mockContext);

        // The component should now hold the supplied context
        assertSame("Context should be propagated to ContextAware target", mockContext, component.getContext());

        // ----- Scenario 2: target does NOT implement ContextAware -----
        Object plainTarget = new Object();               // does not implement ContextAware
        PropertySetter plainSetter = new PropertySetter(cache, plainTarget);

        // No exception should be thrown and the mock context should not be interacted with
        plainSetter.setContext(mockContext);
        // Verify that the mock context had zero interactions (setContext should not call any method on it)
        verifyNoInteractions(mockContext);
    }
}
