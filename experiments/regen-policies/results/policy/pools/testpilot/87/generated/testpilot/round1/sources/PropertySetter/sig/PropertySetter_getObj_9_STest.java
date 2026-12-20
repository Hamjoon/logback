package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.StringUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link PropertySetter#getObj()}.
 */
public class PropertySetter_getObj_9_STest {

    /**
     * Verifies that {@link PropertySetter#getObj()} returns the exact instance that was
     * supplied to the {@link PropertySetter} constructor, even after properties have been
     * set via {@link PropertySetter#setProperty(String, String)}.
     */
    @Test
    public void testGetObj() throws PropertySetterException {
        // Arrange: a simple bean with a mutable property
        SimpleBean bean = new SimpleBean();

        // Act: create a PropertySetter for the bean and set a property
        PropertySetter setter = new PropertySetter(bean);
        setter.setProperty("name", "logback-test");

        // Assert: getObj() must return the original bean instance
        assertSame("PropertySetter#getObj() should return the original bean", bean, setter.getObj());

        // Additionally, verify that the property was indeed set on the bean
        assertEquals("The bean's name property should have been set via PropertySetter",
                "logback-test", bean.getName());
    }

    /**
     * A minimal JavaBean used for the test. It only contains a single
     * {@code name} property with standard getter and setter.
     */
    public static class SimpleBean {
        private String name;

        public SimpleBean() {
            // default constructor
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
