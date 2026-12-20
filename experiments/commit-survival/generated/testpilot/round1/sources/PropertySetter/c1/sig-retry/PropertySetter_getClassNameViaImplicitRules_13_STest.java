package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertySetter_getClassNameViaImplicitRules_13_STest {

    @Test
    public void testGetClassNameViaImplicitRules() throws Exception {
        // --------------------------------------------------------------------
        // 1. Positive path – the registry supplies a DefaultClass that maps the
        //    supplied name to java.lang.String. The method must resolve this to
        //    String.class.
        // --------------------------------------------------------------------
        DefaultNestedComponentRegistry registry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Mock a concrete DefaultClass (the real class is abstract)
        DefaultClass defaultClass = Mockito.mock(DefaultClass.class);
        Mockito.when(defaultClass.getClassName()).thenReturn("java.lang.String");

        // The registry is asked for a DefaultClass for the component name "myComponent".
        Mockito.when(registry.getDefaultClass("myComponent")).thenReturn(defaultClass);

        // PropertySetter needs a BeanDescriptionCache and a target object.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, new Object());

        // The aggregation type constant name depends on the Logback version.
        // In recent versions it is AS_ELEMENT, in older ones it is ELEMENT.
        // Using a fallback approach that works for both:
        AggregationType aggregationType;
        try {
            aggregationType = AggregationType.valueOf("AS_ELEMENT");
        } catch (IllegalArgumentException e) {
            aggregationType = AggregationType.valueOf("ELEMENT");
        }

        Class<?> result = setter.getClassNameViaImplicitRules(
                "myComponent",
                aggregationType,
                registry);

        assertThat("The resolved class should be java.lang.String", result, equalTo(String.class));

        // --------------------------------------------------------------------
        // 2. Negative path – the registry does NOT know the component name.
        //    The method is expected to throw PropertySetterException.
        // --------------------------------------------------------------------
        Mockito.when(registry.getDefaultClass("unknownComponent")).thenReturn(null);

        try {
            setter.getClassNameViaImplicitRules(
                    "unknownComponent",
                    aggregationType,
                    registry);
            fail("Expected PropertySetterException because the component name cannot be resolved");
        } catch (PropertySetterException ex) {
            // Verify that the exception message contains the problematic name.
            assertThat(ex.getMessage(), containsString("unknownComponent"));
        }
    }
}
