package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PropertySetter#getClassNameViaImplicitRules(String, AggregationType, DefaultNestedComponentRegistry)}.
 */
public class PropertySetter_getClassNameViaImplicitRules_10_STest {

    @Test
    public void testGetClassNameViaImplicitRules() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a dummy component class and a mocked registry that will
        // return that class when asked for the name "dummyComponent".
        // -----------------------------------------------------------------
        class DummyComponent {
            // no behaviour needed – just a marker class
        }

        DefaultNestedComponentRegistry registry = Mockito.mock(DefaultNestedComponentRegistry.class);
        Mockito.when(registry.getComponentClass("dummyComponent", AggregationType.AS_BASIC_PROPERTY))
               .thenReturn(DummyComponent.class);

        // PropertySetter needs a target object; the concrete type is irrelevant for this test.
        PropertySetter setter = new PropertySetter(new Object());

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        Class<?> resolvedClass = setter.getClassNameViaImplicitRules(
                "dummyComponent",
                AggregationType.AS_BASIC_PROPERTY,
                registry);

        // -----------------------------------------------------------------
        // Assert – the class returned by the method must be the one supplied
        // by the mocked registry.
        // -----------------------------------------------------------------
        assertEquals("The resolved class should be DummyComponent.class",
                DummyComponent.class, resolvedClass);
    }
}
