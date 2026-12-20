package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PropertySetter#getClassNameViaImplicitRules(String, AggregationType, DefaultNestedComponentRegistry)}.
 */
public class PropertySetter_getClassNameViaImplicitRules_10_STest {

    @Test
    public void testGetClassNameViaImplicitRules() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a dummy component class and a real registry that will
        // return that class when asked for the name "dummyComponent".
        // -----------------------------------------------------------------
        class DummyComponent {
            // no behaviour needed – just a marker class
        }

        // Use a real registry and register the dummy component class.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.registerComponentClass("dummyComponent", DummyComponent.class);

        // PropertySetter needs a BeanDescriptionCache and a target object.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, new Object());

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        Class<?> resolvedClass = setter.getClassNameViaImplicitRules(
                "dummyComponent",
                AggregationType.AS_BASIC_PROPERTY,
                registry);

        // -----------------------------------------------------------------
        // Assert – the class returned by the method must be the one supplied
        // by the registry.
        // -----------------------------------------------------------------
        assertEquals("The resolved class should be DummyComponent.class",
                DummyComponent.class, resolvedClass);
    }
}
