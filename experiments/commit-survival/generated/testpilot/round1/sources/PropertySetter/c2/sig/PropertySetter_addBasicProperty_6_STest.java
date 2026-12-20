package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_addBasicProperty_6_STest {

    // Simple bean used for the test
    public static class SimpleBean {
        private String name;
        private int age;

        public String getName() {
            return name;
        }
        public void setName(String name) {
            this.name = name;
        }
        public int getAge() {
            return age;
        }
        public void setAge(int age) {
            this.age = age;
        }
    }

    @Test
    public void testAddBasicProperty() throws Exception {
        // Arrange: create a bean and a PropertySetter for it
        SimpleBean bean = new SimpleBean();
        PropertySetter setter = new PropertySetter(bean, new ContextAwareBase() {});

        // Act: set a String property and an int property using the method under test
        setter.addBasicProperty("name", "Alice");
        setter.addBasicProperty("age", "30");

        // Assert: the bean's fields have been correctly populated
        assertEquals("Alice", bean.getName());
        assertEquals(30, bean.getAge());

        // Act & Assert: trying to set a non‑existent property must raise an exception
        try {
            setter.addBasicProperty("nonExistent", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException expected) {
            // expected exception – verify that the message mentions the property name
            assertTrue(expected.getMessage().contains("nonExistent"));
        }
    }
}
