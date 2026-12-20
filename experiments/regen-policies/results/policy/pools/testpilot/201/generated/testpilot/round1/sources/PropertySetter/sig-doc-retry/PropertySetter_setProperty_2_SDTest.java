package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Fixed test for {@link PropertySetter#setProperty(String, String)}.
 *
 * The original test used a constructor that expected a {@code Context} argument,
 * but in the current Logback version the {@code PropertySetter} constructor
 * requires a {@code BeanDescriptionCache}.  This test now creates a
 * {@code BeanDescriptionCache} instance and passes it to the constructor.
 */
public class PropertySetter_setProperty_2_SDTest {

    // Simple bean used to verify that PropertySetter correctly invokes setters
    public static class SimpleBean {
        private String name;
        private int count;
        private boolean active;

        public void setName(String name) {
            this.name = name;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public String getName() {
            return name;
        }

        public int getCount() {
            return count;
        }

        public boolean isActive() {
            return active;
        }
    }

    @Test
    public void testSetProperty() throws Exception {
        // arrange
        SimpleBean bean = new SimpleBean();
        // PropertySetter now expects a BeanDescriptionCache, not a Context
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(bean, cache);

        // act – set properties of different types
        setter.setProperty("name", "hello");
        setter.setProperty("count", "123");
        setter.setProperty("active", "true");

        // assert – values have been converted and applied correctly
        assertEquals("hello", bean.getName());
        assertEquals(123, bean.getCount());
        assertTrue(bean.isActive());

        // assert – an invalid conversion should raise PropertySetterException
        try {
            setter.setProperty("count", "notANumber");
            fail("Expected PropertySetterException due to invalid integer conversion");
        } catch (PropertySetterException e) {
            // expected path
            assertThat(e.getMessage(), Matchers.containsString("count"));
        }
    }
}
