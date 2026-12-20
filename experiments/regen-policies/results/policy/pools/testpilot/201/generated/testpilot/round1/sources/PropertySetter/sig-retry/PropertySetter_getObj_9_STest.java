package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObj_9_STest {

    // Simple bean used for testing PropertySetter
    public static class TestBean {
        private String value;

        public void setValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testGetObj() throws PropertySetterException {
        // Arrange: create a bean instance and wrap it with PropertySetter
        TestBean bean = new TestBean();

        // PropertySetter now requires a BeanDescriptionCache instance as first argument
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act & Assert: getObj should return the original bean instance
        assertSame("PropertySetter#getObj() must return the original object", bean, setter.getObj());

        // Further verify that the setter still returns the same object after a property change
        setter.setProperty("value", "hello");
        assertEquals("The bean's property should have been set via PropertySetter", "hello", bean.getValue());
        assertSame("PropertySetter#getObj() must continue to return the same object after setting a property",
                bean, setter.getObj());
    }
}
