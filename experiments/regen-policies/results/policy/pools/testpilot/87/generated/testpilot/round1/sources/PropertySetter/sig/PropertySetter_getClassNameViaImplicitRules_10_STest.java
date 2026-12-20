package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertySetter_getClassNameViaImplicitRules_10_STest {

    /**
     * A simple dummy component used only for the purpose of this test.
     */
    public static class DummyComponent {
        // no‑op
    }

    @Test
    public void testGetClassNameViaImplicitRules() throws Exception {
        // Arrange – create a mock Context (PropertySetter only needs it for construction)
        Context mockContext = Mockito.mock(Context.class);

        // The target object on which PropertySetter would normally operate – it is irrelevant for this test.
        Object dummyTarget = new Object();

        // Create the PropertySetter instance under test.
        PropertySetter setter = new PropertySetter(dummyTarget, mockContext);

        // Prepare a registry that knows an implicit rule mapping the element name "dummy" to DummyComponent.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // The API of DefaultNestedComponentRegistry provides addImplicitRule(String, Class<?>).
        // If the actual method name differs in a particular Logback version, adjust accordingly.
        registry.addImplicitRule("dummy", DummyComponent.class);

        // Act – invoke the method under test.
        Class<?> result = setter.getClassNameViaImplicitRules(
                "dummy",                     // element name we registered
                AggregationType.NOT_NULL,   // aggregation type (any non‑null value works for this path)
                registry);

        // Assert – the returned class must be exactly the class we registered.
        assertNotNull("The method should return a non‑null class for a known implicit rule", result);
        assertEquals("The returned class should match the class registered in the registry",
                DummyComponent.class, result);
    }
}
