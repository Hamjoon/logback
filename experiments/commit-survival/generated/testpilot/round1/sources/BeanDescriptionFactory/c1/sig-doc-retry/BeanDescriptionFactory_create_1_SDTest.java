package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.beans.PropertyDescriptor;

/**
 * Tests for {@link BeanDescriptionFactory#create(Class)}.
 */
public class BeanDescriptionFactory_create_1_SDTest {

    /**
     * Simple bean used for introspection.
     */
    public static class MyBean {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    /**
     * Helper that looks up a {@link PropertyDescriptor} by property name.
     */
    private static PropertyDescriptor findPropertyDescriptor(BeanDescription bd, String propertyName) {
        PropertyDescriptor[] pds = bd.getPropertyDescriptors();
        if (pds != null) {
            for (PropertyDescriptor pd : pds) {
                if (propertyName.equals(pd.getName())) {
                    return pd;
                }
            }
        }
        return null;
    }

    @Test
    public void testCreate() {
        // BeanDescriptionFactory#create is an instance method, so we need an instance.
        BeanDescriptionFactory factory = new BeanDescriptionFactory();

        // First creation – should produce a non‑null description
        BeanDescription bd1 = factory.create(MyBean.class);
        assertNotNull("BeanDescription should not be null", bd1);

        // The description must contain a property descriptor for the 'name' property
        PropertyDescriptor pd = findPropertyDescriptor(bd1, "name");
        assertNotNull("PropertyDescriptor for 'name' should not be null", pd);
        assertEquals("Getter method name should be getName", "getName", pd.getReadMethod().getName());
        assertEquals("Setter method name should be setName", "setName", pd.getWriteMethod().getName());

        // Subsequent calls for the same class should return the cached instance
        BeanDescription bd2 = factory.create(MyBean.class);
        assertSame("BeanDescription should be cached and return the same instance", bd1, bd2);
    }
}
