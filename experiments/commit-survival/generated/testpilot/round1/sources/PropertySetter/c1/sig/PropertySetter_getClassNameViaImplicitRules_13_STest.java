package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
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
        // The registry is asked for a DefaultClass for the component name "myComponent".
        // We make it return a DefaultClass whose class name is "java.lang.String".
        Mockito.when(registry.getDefaultClass("myComponent"))
               .thenReturn(new DefaultClass("java.lang.String"));

        // PropertySetter needs a target object; any object works for this test.
        PropertySetter setter = new PropertySetter(new Object());

        Class<?> result = setter.getClassNameViaImplicitRules(
                "myComponent",
                AggregationType.AS_ELEMENT,   // aggregation type is irrelevant for this path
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
                    AggregationType.AS_ELEMENT,
                    registry);
            fail("Expected PropertySetterException because the component name cannot be resolved");
        } catch (PropertySetterException ex) {
            // Verify that the exception message contains the problematic name.
            assertThat(ex.getMessage(), containsString("unknownComponent"));
        }
    }
}
