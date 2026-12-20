package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.matches;

/**
 * Tests for {@link PropertySetter#setProperty(String, String)}.
 */
public class PropertySetter_setProperty_2_SBDTest {

    // Simple bean used for the test
    public static class TestBean {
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
    public void testSetProperty() throws PropertySetterException {
        // ------------------------------------------------------------
        // 1. Normal property setting (String, int, boolean)
        // ------------------------------------------------------------
        TestBean bean = new TestBean();
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        PropertySetter setter = new PropertySetter(bean, mockCache);

        setter.setProperty("name", "Alice");
        setter.setProperty("count", "7");
        setter.setProperty("active", "true");

        assertEquals("Alice", bean.getName());
        assertEquals(7, bean.getCount());
        assertTrue(bean.isActive());

        // ------------------------------------------------------------
        // 2. Null value – should be ignored and leave the property unchanged
        // ------------------------------------------------------------
        bean.setName("Bob");
        setter.setProperty("name", null);
        assertEquals("Bob", bean.getName());

        // ------------------------------------------------------------
        // 3. Unknown property – a warning must be emitted via addWarn(...)
        // ------------------------------------------------------------
        PropertySetter spySetter = Mockito.spy(setter);
        spySetter.setProperty("nonexistent", "value");

        // Verify that addWarn was called with a message that contains the expected text.
        Mockito.verify(spySetter).addWarn(matches("No setter for property \\[nonexistent\\].*"));
    }
}
