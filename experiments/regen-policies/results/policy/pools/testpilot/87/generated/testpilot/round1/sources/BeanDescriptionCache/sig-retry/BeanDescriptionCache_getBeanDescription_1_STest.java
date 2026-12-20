package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanDescriptionCache#getBeanDescription(Class)}.
 */
public class BeanDescriptionCache_getBeanDescription_1_STest {

    // Simple bean used for introspection
    public static class TestBean {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testGetBeanDescription() throws Exception {
        // BeanDescriptionCache requires a Context; use a simple ContextBase implementation.
        Context context = new ContextBase();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);

        // First retrieval – should produce a non‑null description
        Object bd1 = cache.getBeanDescription(TestBean.class);
        assertNotNull("First BeanDescription should not be null", bd1);

        // Second retrieval – should return the same cached instance
        Object bd2 = cache.getBeanDescription(TestBean.class);
        assertSame("BeanDescription should be cached and identical on subsequent calls", bd1, bd2);

        // Verify that the description contains the expected property descriptor for 'name'
        Method getPropsMethod = bd1.getClass().getMethod("getPropertyDescriptors");
        Object result = getPropsMethod.invoke(bd1);
        assertTrue("Result of getPropertyDescriptors should be an array of PropertyDescriptor",
                result instanceof PropertyDescriptor[]);

        PropertyDescriptor[] descriptors = (PropertyDescriptor[]) result;
        assertThat("There should be at least one property descriptor",
                descriptors.length, Matchers.greaterThanOrEqualTo(1));

        boolean foundName = false;
        for (PropertyDescriptor pd : descriptors) {
            if ("name".equals(pd.getName())) {
                foundName = true;
                break;
            }
        }
        assertTrue("Property descriptor for 'name' should be present", foundName);
    }
}
