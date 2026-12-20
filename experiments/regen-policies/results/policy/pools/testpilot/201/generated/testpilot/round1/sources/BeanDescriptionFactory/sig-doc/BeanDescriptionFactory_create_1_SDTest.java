package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.beans.PropertyDescriptor;

/**
 * Tests for {@link BeanDescriptionFactory#create(Class)}.
 */
public class BeanDescriptionFactory_create_1_SDTest {

    /** Simple bean used for introspection tests. */
    public static class SimpleBean {
        private String foo;
        private int count;

        public String getFoo() {
            return foo;
        }

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }

    @Test
    public void testCreate() {
        // First creation – should produce a non‑null description
        BeanDescription desc1 = BeanDescriptionFactory.create(SimpleBean.class);
        assertNotNull("BeanDescription should not be null", desc1);
        assertEquals("Bean class should be SimpleBean", SimpleBean.class, desc1.getBeanClass());

        // Second creation – should return the cached instance
        BeanDescription desc2 = BeanDescriptionFactory.create(SimpleBean.class);
        assertSame("Factory should cache BeanDescription instances", desc1, desc2);

        // Verify that expected property descriptors are present
        PropertyDescriptor fooPd = desc1.getPropertyDescriptor("foo");
        assertNotNull("PropertyDescriptor for 'foo' should exist", fooPd);
        assertEquals("Getter for 'foo' should be getFoo()", "getFoo", fooPd.getReadMethod().getName());
        assertEquals("Setter for 'foo' should be setFoo()", "setFoo", fooPd.getWriteMethod().getName());

        PropertyDescriptor countPd = desc1.getPropertyDescriptor("count");
        assertNotNull("PropertyDescriptor for 'count' should exist", countPd);
        assertEquals("Getter for 'count' should be getCount()", "getCount", countPd.getReadMethod().getName());
        assertEquals("Setter for 'count' should be setCount()", "setCount", countPd.getWriteMethod().getName());

        // Ensure the set of property names matches expectations
        String[] propNames = desc1.getPropertyNames();
        assertThat("Property names should contain 'foo' and 'count'",
                propNames, Matchers.arrayContainingInAnyOrder("foo", "count"));
    }
}
