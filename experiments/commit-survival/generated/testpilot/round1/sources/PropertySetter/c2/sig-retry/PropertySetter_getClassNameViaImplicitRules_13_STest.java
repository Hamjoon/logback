package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link PropertySetter#getClassNameViaImplicitRules(String, AggregationType, DefaultNestedComponentRegistry)}.
 */
public class PropertySetter_getClassNameViaImplicitRules_13_STest {

    @Test
    public void testGetClassNameViaImplicitRules() throws PropertySetterException {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        final String componentName = "myComponent";

        // Create a simple DefaultNestedComponentRegistry that returns a DefaultClass
        // mapping the component name to java.lang.String.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry() {
            @Override
            public DefaultClass getDefaultClass(String name) {
                // DefaultClass has a constructor (String name, Class<?> clazz)
                return new DefaultClass(name, String.class);
            }
        };

        // PropertySetter now requires a BeanDescriptionCache and a target object.
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), new Object());

        // Use the first enum constant of AggregationType – this works regardless of the
        // exact constant names present in the version of Logback used for the test.
        AggregationType aggregationType = AggregationType.values()[0];

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Class<?> resolvedClass = setter.getClassNameViaImplicitRules(
                componentName,
                aggregationType,
                registry);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals("The class resolved via implicit rules should be String.class",
                String.class, resolvedClass);
    }
}
