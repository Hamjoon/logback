package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_setProperty_2_SBDTest {

    /**
     * Simple bean used to verify that PropertySetter correctly converts
     * String values to the appropriate target types (String, int, boolean)
     * and that a null value is ignored.
     */
    public static class TestBean {
        private String name;
        private int count;
        private boolean enabled;

        public void setName(String name) {
            this.name = name;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getName() {
            return name;
        }

        public int getCount() {
            return count;
        }

        public boolean isEnabled() {
            return enabled;
        }
    }

    @Test
    public void testSetProperty() throws PropertySetterException {
        // arrange
        TestBean bean = new TestBean();
        // PropertySetter now requires a BeanDescriptionCache instance
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // act – set a String property
        setter.setProperty("name", "logback-test");
        // act – set an int property (value supplied as String)
        setter.setProperty("count", "123");
        // act – set a boolean property (value supplied as String)
        setter.setProperty("enabled", "true");
        // act – attempt to set a property with a null value (should be ignored)
        setter.setProperty("name", null);

        // assert – verify that the bean received the converted values
        assertEquals("logback-test", bean.getName());
        assertEquals(123, bean.getCount());
        assertTrue(bean.isEnabled());

        // assert – the null value must not have altered the existing value
        // (the name should still be the one set before the null call)
        assertEquals("logback-test", bean.getName());
    }
}
