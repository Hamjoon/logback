package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class BeanDescriptionCache_getBeanDescription_1_SDTest {

    // a simple bean class used for the test
    public static class SampleBean {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    @Test
    public void testGetBeanDescription() {
        // BeanDescriptionCache requires a Context; use a simple ContextBase implementation
        ContextBase context = new ContextBase();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);

        // first request for SampleBean – should create a new description
        Object desc1 = cache.getBeanDescription(SampleBean.class);
        assertNotNull("First bean description must not be null", desc1);

        // second request for the same class – must return the cached instance
        Object desc2 = cache.getBeanDescription(SampleBean.class);
        assertNotNull("Second bean description must not be null", desc2);
        assertSame("Bean description should be cached and identical for the same class",
                desc1, desc2);

        // request for a different class – must produce a different description object
        Object desc3 = cache.getBeanDescription(Integer.class);
        assertNotNull("Bean description for a different class must not be null", desc3);
        assertNotSame("Bean description for different classes must not be the same instance",
                desc1, desc3);
    }
}
