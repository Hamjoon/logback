package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescriptionFactory_create_1_SDTest {

    // Simple bean used for the test
    public static class TestBean {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    @Test
    public void testCreate() {
        BeanDescriptionFactory factory = new BeanDescriptionFactory();

        // First creation – should return a non‑null description
        BeanDescription desc1 = factory.create(TestBean.class);
        assertNotNull("BeanDescription should not be null", desc1);

        // The description must expose the 'value' property
        assertNotNull("Property descriptor for 'value' should be present",
                desc1.getPropertyDescriptor("value"));

        // Unknown property should yield null
        assertNull("Non‑existent property should return null",
                desc1.getPropertyDescriptor("nonexistent"));

        // Second creation for the same class – should return the cached instance
        BeanDescription desc2 = factory.create(TestBean.class);
        assertSame("Factory should cache BeanDescription instances", desc1, desc2);
    }
}
