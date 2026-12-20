package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;

import java.beans.PropertyDescriptor;

import static org.junit.Assert.*;

public class BeanDescriptionFactory_create_1_STest {

    @Test
    public void testCreate() {
        // Simple bean with a readable/writable property
        class SimpleBean {
            private String foo;

            public String getFoo() {
                return foo;
            }

            public void setFoo(String foo) {
                this.foo = foo;
            }
        }

        // BeanDescriptionFactory#create is an instance method, so we need an instance.
        BeanDescriptionFactory factory = new BeanDescriptionFactory();

        // First creation – should produce a non‑null BeanDescription
        BeanDescription bd1 = factory.create(SimpleBean.class);
        assertNotNull("BeanDescription should not be null on first creation", bd1);

        // Verify that the property descriptor for 'foo' is present and correct.
        // BeanDescription does not expose a direct getPropertyDescriptor(String) method,
        // so we look it up via the array returned by getPropertyDescriptors().
        PropertyDescriptor pd = null;
        for (PropertyDescriptor descriptor : bd1.getPropertyDescriptors()) {
            if ("foo".equals(descriptor.getName())) {
                pd = descriptor;
                break;
            }
        }
        assertNotNull("PropertyDescriptor for 'foo' should be present", pd);
        assertEquals("Getter method name should be getFoo", "getFoo", pd.getReadMethod().getName());
        assertEquals("Setter method name should be setFoo", "setFoo", pd.getWriteMethod().getName());

        // Second creation – should return the same cached instance
        BeanDescription bd2 = factory.create(SimpleBean.class);
        assertSame("BeanDescription should be cached and identical on subsequent calls", bd1, bd2);
    }
}
