package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObj_9_SBTest {

    @Test
    public void testGetObj() throws Exception {
        // A simple bean with a writable property
        class SimpleBean {
            private String name;
            public void setName(String name) { this.name = name; }
            public String getName() { return name; }
        }

        SimpleBean bean = new SimpleBean();

        // Create a BeanDescriptionCache (required by PropertySetter's constructor)
        BeanDescriptionCache cache = new BeanDescriptionCache();

        // Create a PropertySetter for the bean using the required constructor
        PropertySetter setter = new PropertySetter(cache, bean);

        // Verify that getObj() returns the original bean instance
        assertSame("getObj() should return the original bean", bean, setter.getObj());

        // Use the setter to set a property and ensure the bean is still the same instance
        setter.setProperty("name", "testValue");
        assertSame("After setting a property, getObj() should still return the original bean", bean, setter.getObj());

        // Verify that the property was actually set on the bean
        assertEquals("The property 'name' should be set to 'testValue'", "testValue", bean.getName());
    }
}
