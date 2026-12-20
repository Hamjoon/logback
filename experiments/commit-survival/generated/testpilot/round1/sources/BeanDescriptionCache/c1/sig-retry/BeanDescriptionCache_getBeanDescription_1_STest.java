package ch.qos.logback.core.joran.util.beans;

// ch.qos.logback.core.joran.util.beans.BeanDescriptionCache
// public BeanDescription getBeanDescription(Class<?> clazz)

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescriptionCache_getBeanDescription_1_STest {

    // Simple bean used for introspection
    public static class TestBean {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    // Subclass of TestBean to verify distinct cache entries per class
    public static class TestBeanSub extends TestBean {
        private int age;
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    @Test
    public void testGetBeanDescription() {
        // BeanDescriptionCache requires a Context; use a simple ContextBase implementation
        Context context = new ContextBase();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);

        // First retrieval for TestBean – should create a new BeanDescription
        BeanDescription bd1 = cache.getBeanDescription(TestBean.class);
        assertNotNull("BeanDescription for TestBean should not be null", bd1);

        // Second retrieval for the same class – should return the cached instance
        BeanDescription bd2 = cache.getBeanDescription(TestBean.class);
        assertSame("BeanDescription should be cached and identical on subsequent calls", bd1, bd2);

        // Retrieval for a different class (subclass) – should produce a distinct BeanDescription
        BeanDescription bd3 = cache.getBeanDescription(TestBeanSub.class);
        assertNotNull("BeanDescription for TestBeanSub should not be null", bd3);
        assertNotSame("BeanDescription for different classes must not be the same instance", bd1, bd3);
    }
}
