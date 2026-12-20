package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link PropertySetter#getClassNameViaImplicitRules(String, AggregationType, DefaultNestedComponentRegistry)}.
 */
public class PropertySetter_getClassNameViaImplicitRules_13_STest {

    @Test
    public void testGetClassNameViaImplicitRules() throws PropertySetterException {
        // Arrange ------------------------------------------------------------
        // The component name we will ask the registry for.
        final String componentName = "myComponent";

        // Mock the DefaultClass that the registry is supposed to return.
        DefaultClass mockDefaultClass = Mockito.mock(DefaultClass.class);
        Mockito.when(mockDefaultClass.getClazz()).thenReturn(String.class);

        // Mock the registry to return the mocked DefaultClass for the given name.
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);
        Mockito.when(mockRegistry.getDefaultClass(componentName)).thenReturn(mockDefaultClass);

        // PropertySetter needs a target object; it is not used by the method under test.
        PropertySetter setter = new PropertySetter(new Object());

        // Act ----------------------------------------------------------------
        Class<?> resolvedClass = setter.getClassNameViaImplicitRules(
                componentName,
                AggregationType.AS_ELEMENT,
                mockRegistry);

        // Assert -------------------------------------------------------------
        assertEquals("The class resolved via implicit rules should be String.class",
                String.class, resolvedClass);
    }
}
