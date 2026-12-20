package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.beans.PropertyDescriptor;

/**
 * Tests for {@link BeanDescriptionFactory#create(Class)}.
 */
public class BeanDescriptionFactory_create_1_STest {

    // Simple bean used for the test
    public static class SimpleBean {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testCreate() {
        // First creation – should return a non‑null BeanDescription
        BeanDescription bd1 = BeanDescriptionFactory.create(SimpleBean.class);
        assertNotNull("BeanDescription should not be null", bd1);

        // Verify that the property 'name' is discovered with both getter and setter
        PropertyDescriptor[] descriptors = bd1.getPropertyDescriptors();
        assertNotNull("Property descriptors array should not be null", descriptors);
        boolean nameFound = false;
        for (PropertyDescriptor pd : descriptors) {
            if ("name".equals(pd.getName())) {
                nameFound = true;
                assertNotNull("Getter for 'name' should be present", pd.getReadMethod());
                assertNotNull("Setter for 'name' should be present", pd.getWriteMethod());
                break;
            }
        }
        assertTrue("Property 'name' should be present in BeanDescription", nameFound);

        // Second creation with the same class – should return the cached instance
        BeanDescription bd2 = BeanDescriptionFactory.create(SimpleBean.class);
        assertSame("BeanDescription should be cached and identical for the same class", bd1, bd2);
    }
}
