package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertySetter#setProperty(String, String)}.
 */
public class PropertySetter_setProperty_2_STest {

    // Simple bean used for property injection tests
    public static class SampleBean {
        private String name;
        private int count;
        private boolean active;
        private AggregationType aggregationType;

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

        public AggregationType getAggregationType() {
            return aggregationType;
        }
        public void setAggregationType(AggregationType aggregationType) {
            this.aggregationType = aggregationType;
        }
    }

    @Test
    public void testSetProperty() {
        // -------------------------------------------------
        // 1. Happy‑path: set a variety of supported types
        // -------------------------------------------------
        SampleBean bean = new SampleBean();
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        setter.setProperty("name", "testName");
        setter.setProperty("count", "123");
        setter.setProperty("active", "true");
        setter.setProperty("aggregationType", "SUM");

        assertEquals("testName", bean.getName());
        assertEquals(123, bean.getCount());
        assertTrue(bean.isActive());

        // AggregationType may be an enum or a class; we verify the string representation.
        assertNotNull(bean.getAggregationType());
        assertEquals("SUM", bean.getAggregationType().toString());

        // -------------------------------------------------
        // 2. Unknown property – should raise an exception
        // -------------------------------------------------
        try {
            setter.setProperty("nonexistent", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException e) {
            // The exception is expected; optionally verify the message contains the property name
            assertThat(e.getMessage(), Matchers.containsString("nonexistent"));
        }

        // -------------------------------------------------
        // 3. Invalid conversion – e.g., non‑numeric string for int
        // -------------------------------------------------
        try {
            setter.setProperty("count", "notANumber");
            fail("Expected PropertySetterException for conversion error");
        } catch (PropertySetterException e) {
            // The exception is expected; optionally verify the message mentions the target property
            assertThat(e.getMessage(), Matchers.containsString("count"));
        }
    }
}
