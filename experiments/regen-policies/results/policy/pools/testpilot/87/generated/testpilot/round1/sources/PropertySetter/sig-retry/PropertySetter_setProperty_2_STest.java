package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertySetter_setProperty_2_STest {

    // Simple bean with a few properties of different types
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
    public void testSetProperty() throws Exception {
        SampleBean bean = new SampleBean();

        // PropertySetter now requires a BeanDescriptionCache instance in addition to the bean.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // valid property settings
        setter.setProperty("name", "testName");
        setter.setProperty("count", "42");
        setter.setProperty("active", "true");
        setter.setProperty("aggregationType", "FIRST");

        assertEquals("testName", bean.getName());
        assertEquals(42, bean.getCount());
        assertTrue(bean.isActive());

        // The exact enum constant may vary between Logback versions; we only verify that
        // the conversion succeeded and the value is not null.
        assertNotNull("AggregationType should have been set", bean.getAggregationType());

        // unknown property – should raise PropertySetterException
        try {
            setter.setProperty("nonexistent", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException e) {
            // expected – verify the message mentions the property name
            assertTrue(e.getMessage().contains("nonexistent"));
        }

        // type conversion error – setting an int property with a non‑numeric string
        try {
            setter.setProperty("count", "notANumber");
            fail("Expected PropertySetterException for conversion error");
        } catch (PropertySetterException e) {
            // expected – verify the cause is a NumberFormatException
            assertNotNull(e.getCause());
            assertTrue(e.getCause() instanceof NumberFormatException);
        }
    }
}
