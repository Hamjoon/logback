package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_addBasicProperty_6_STest {

    // Simple bean used for testing property setting
    public static class SimpleBean {
        private String stringProp;
        private int intProp;

        public String getStringProp() {
            return stringProp;
        }

        public void setStringProp(String stringProp) {
            this.stringProp = stringProp;
        }

        public int getIntProp() {
            return intProp;
        }

        public void setIntProp(int intProp) {
            this.intProp = intProp;
        }
    }

    @Test
    public void testAddBasicProperty() throws PropertySetterException {
        // Arrange: create a bean, a BeanDescriptionCache and a PropertySetter for it
        SimpleBean bean = new SimpleBean();
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act: set a String property and an int property using the String overload
        setter.addBasicProperty("stringProp", "hello world");
        setter.addBasicProperty("intProp", "42");

        // Assert: the bean's properties have been correctly populated
        assertEquals("hello world", bean.getStringProp());
        assertEquals(42, bean.getIntProp());

        // Act & Assert: trying to set a non‑existent property must raise an exception
        try {
            setter.addBasicProperty("nonExistent", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException e) {
            // Expected path – the exception message should contain the property name
            assertTrue(e.getMessage().contains("nonExistent"));
        }
    }
}
