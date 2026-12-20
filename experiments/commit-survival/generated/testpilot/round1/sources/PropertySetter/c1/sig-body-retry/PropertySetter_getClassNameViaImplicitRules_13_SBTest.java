package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PropertySetter#getClassNameViaImplicitRules(String, AggregationType, DefaultNestedComponentRegistry)}.
 * The test verifies that when the {@link DefaultNestedComponentRegistry} supplies a class,
 * the method returns that class without invoking any further implicit‑rule logic.
 */
public class PropertySetter_getClassNameViaImplicitRules_13_SBTest {

    @Test
    public void testGetClassNameViaImplicitRules() {
        // ----- arrange -------------------------------------------------------
        // a dummy target object for the PropertySetter
        Object target = new Object();

        // the PropertySetter under test – it needs a BeanDescriptionCache and the target object
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), target);

        // mock the registry to return a specific class for the given name
        DefaultNestedComponentRegistry registry = Mockito.mock(DefaultNestedComponentRegistry.class);
        Class<?> expectedClass = String.class; // any concrete class works
        String propertyName = "myComponent";

        // use a cast to satisfy the generic signature of the mocked method
        Mockito.when(registry.findDefaultComponentType(target.getClass(), propertyName))
               .thenReturn((Class) expectedClass);

        // ----- act -----------------------------------------------------------
        Class<?> actualClass = setter.getClassNameViaImplicitRules(
                propertyName,
                AggregationType.NOT_FOUND, // aggregation type is irrelevant when registry wins
                registry);

        // ----- assert --------------------------------------------------------
        assertEquals("The class returned should be the one supplied by the registry",
                expectedClass, actualClass);
    }
}
