package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObj_8_STest {

    // Simple bean used for the test
    public static class TestBean {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    @Test
    public void testGetObj() throws PropertySetterException {
        // Arrange: create a bean instance and a PropertySetter for it
        TestBean bean = new TestBean();
        PropertySetter setter = new PropertySetter(bean, new BeanDescriptionCache());

        // Act & Assert: getObj should return the original bean instance
        assertSame("getObj must return the original target object", bean, setter.getObj());

        // Change a property via the setter and verify the bean is still the same instance
        setter.setProperty("value", "hello");
        assertEquals("hello", bean.getValue());
        assertSame("getObj must continue to return the same instance after property changes", bean, setter.getObj());
    }
}
