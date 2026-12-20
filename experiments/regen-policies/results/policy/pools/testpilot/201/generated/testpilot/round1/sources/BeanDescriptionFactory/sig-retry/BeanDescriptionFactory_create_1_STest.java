package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;

import java.beans.PropertyDescriptor;
import java.util.Map;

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
        // Obtain the factory instance (the create method is non‑static)
        BeanDescriptionFactory factory = BeanDescriptionFactory.getInstance();

        // First creation – should return a non‑null BeanDescription
        BeanDescription bd1 = factory.create(SimpleBean.class);
        assertNotNull("BeanDescription should not be null", bd1);

        // Verify that the property 'name' is discovered with both getter and setter
        Map<String, PropertyDescriptor> descriptorMap = bd1.getPropertyDescriptorMap();
        assertNotNull("Property descriptor map should not be null", descriptorMap);
        PropertyDescriptor pd = descriptorMap.get("name");
        assertNotNull("Property 'name' should be present in BeanDescription", pd);
        assertNotNull("Getter for 'name' should be present", pd.getReadMethod());
        assertNotNull("Setter for 'name' should be present", pd.getWriteMethod());

        // Second creation with the same class – should return the cached instance
        BeanDescription bd2 = factory.create(SimpleBean.class);
        assertSame("BeanDescription should be cached and identical for the same class", bd1, bd2);
    }
}
