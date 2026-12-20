package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.beans.PropertyDescriptor;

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
        // BeanDescriptionFactory now requires a Context instance
        Context context = new ContextBase();
        BeanDescriptionFactory factory = new BeanDescriptionFactory(context);

        // First creation – should return a non‑null description
        BeanDescription desc1 = factory.create(TestBean.class);
        assertNotNull("BeanDescription should not be null", desc1);

        // The description must expose the 'value' property
        PropertyDescriptor valuePd = null;
        for (PropertyDescriptor pd : desc1.getPropertyDescriptors()) {
            if ("value".equals(pd.getName())) {
                valuePd = pd;
                break;
            }
        }
        assertNotNull("Property descriptor for 'value' should be present", valuePd);

        // Unknown property should yield null (i.e., not found among descriptors)
        PropertyDescriptor nonexistentPd = null;
        for (PropertyDescriptor pd : desc1.getPropertyDescriptors()) {
            if ("nonexistent".equals(pd.getName())) {
                nonexistentPd = pd;
                break;
            }
        }
        assertNull("Non‑existent property should not be found", nonexistentPd);

        // Second creation for the same class – should return the cached instance
        BeanDescription desc2 = factory.create(TestBean.class);
        assertSame("Factory should cache BeanDescription instances", desc1, desc2);
    }
}
