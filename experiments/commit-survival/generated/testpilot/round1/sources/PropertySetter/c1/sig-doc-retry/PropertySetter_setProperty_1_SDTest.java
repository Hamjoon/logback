package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class PropertySetter_setProperty_1_SDTest {

    // Simple bean used for exercising PropertySetter#setProperty
    public static class SimpleBean {
        private String name;
        private int count;
        private boolean active;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public boolean isActive() {
            return active;
        }
    }

    @Test
    public void testSetProperty() throws Exception {
        // Arrange
        SimpleBean bean = new SimpleBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(); // required by the current constructor
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act – set properties of different types
        setter.setProperty("name", "hello");
        setter.setProperty("count", "42");
        setter.setProperty("active", "true");

        // Assert – values have been correctly converted and assigned
        assertEquals("hello", bean.getName());
        assertEquals(42, bean.getCount());
        assertTrue(bean.isActive());

        // Act & Assert – attempting to set an unknown property should raise an exception
        try {
            setter.setProperty("nonexistent", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException e) {
            // Verify that the exception message mentions the offending property name
            assertThat(e.getMessage(), Matchers.containsString("nonexistent"));
        }
    }
}
