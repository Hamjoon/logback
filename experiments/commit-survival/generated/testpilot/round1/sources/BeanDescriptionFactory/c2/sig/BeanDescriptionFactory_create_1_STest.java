package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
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

        // First creation – should produce a non‑null BeanDescription
        BeanDescription bd1 = BeanDescriptionFactory.create(SimpleBean.class);
        assertNotNull("BeanDescription should not be null on first creation", bd1);

        // Verify that the property descriptor for 'foo' is present and correct
        PropertyDescriptor pd = bd1.getPropertyDescriptor("foo");
        assertNotNull("PropertyDescriptor for 'foo' should be present", pd);
        assertEquals("Getter method name should be getFoo", "getFoo", pd.getReadMethod().getName());
        assertEquals("Setter method name should be setFoo", "setFoo", pd.getWriteMethod().getName());

        // Second creation – should return the same cached instance
        BeanDescription bd2 = BeanDescriptionFactory.create(SimpleBean.class);
        assertSame("BeanDescription should be cached and identical on subsequent calls", bd1, bd2);
    }
}
