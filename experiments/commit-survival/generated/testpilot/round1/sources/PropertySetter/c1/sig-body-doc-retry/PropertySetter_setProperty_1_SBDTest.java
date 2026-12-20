package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.contains;

/**
 * Tests for {@link PropertySetter#setProperty(String, String)}.
 */
public class PropertySetter_setProperty_1_SBDTest {

    /** Simple bean with a few writable properties. */
    public static class SimpleBean {
        private String name;
        private int count;
        private boolean active;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    @Test
    public void testSetProperty() {
        // Arrange – a bean and a spied PropertySetter so we can verify warnings
        SimpleBean bean = new SimpleBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(); // new constructor requirement
        PropertySetter realSetter = new PropertySetter(cache, bean);
        PropertySetter setter = Mockito.spy(realSetter);

        // Act & Assert – valid String property
        setter.setProperty("name", "hello");
        assertEquals("hello", bean.getName());

        // Act & Assert – valid int property
        setter.setProperty("count", "42");
        assertEquals(42, bean.getCount());

        // Act & Assert – valid boolean property
        setter.setProperty("active", "true");
        assertTrue(bean.isActive());

        // Act – unknown property (should generate a warning)
        setter.setProperty("nonExisting", "value");
        Mockito.verify(setter).addWarn(contains("No setter for property [nonExisting]"));

        // Act – invalid conversion for int (should generate a failure warning)
        setter.setProperty("count", "notANumber");
        Mockito.verify(setter, Mockito.atLeastOnce())
               .addWarn(contains("Failed to set property [count]"));
    }
}
