package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.spi.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertySetter_setProperty_1_STest {

    // Simple bean used for testing PropertySetter
    public static class TestBean {
        private String name;
        private int age;
        private boolean active;
        private AggregationType agg;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }

        public AggregationType getAgg() { return agg; }
        public void setAgg(AggregationType agg) { this.agg = agg; }
    }

    @Test
    public void testSetProperty() {
        // Arrange
        TestBean bean = new TestBean();
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act – set valid properties
        setter.setProperty("name", "John Doe");
        setter.setProperty("age", "42");
        setter.setProperty("active", "true");
        setter.setProperty("agg", "ANY"); // AggregationType enum value

        // Assert – values have been correctly converted and assigned
        assertEquals("John Doe", bean.getName());
        assertEquals(42, bean.getAge());
        assertTrue(bean.isActive());
        assertEquals(AggregationType.ANY, bean.getAgg());

        // Act & Assert – setting an unknown property should raise an exception
        try {
            setter.setProperty("nonExisting", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException e) {
            // Expected path – verify the message mentions the property name
            assertTrue(e.getMessage().contains("nonExisting"));
        }

        // Act & Assert – setting a property with an invalid value type should raise an exception
        try {
            setter.setProperty("age", "notANumber");
            fail("Expected PropertySetterException for invalid int conversion");
        } catch (PropertySetterException e) {
            // Expected path – verify the cause is a NumberFormatException
            assertTrue(e.getCause() instanceof NumberFormatException);
        }
    }
}
