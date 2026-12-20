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
    public static class SampleBean {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    @Test
    public void testGetBeanDescription() {
        // Create a Context required by BeanDescriptionCache
        Context context = new ContextBase();

        // Create a fresh cache instance with the required Context
        BeanDescriptionCache cache = new BeanDescriptionCache(context);

        // First retrieval for SampleBean – should create a new BeanDescription
        BeanDescription bd1 = cache.getBeanDescription(SampleBean.class);
        assertNotNull("BeanDescription for SampleBean must not be null", bd1);

        // Second retrieval for the same class – should return the cached instance
        BeanDescription bd2 = cache.getBeanDescription(SampleBean.class);
        assertSame("BeanDescription should be cached and identical on subsequent calls", bd1, bd2);

        // Retrieval for a different class – must be a different BeanDescription instance
        BeanDescription bdString = cache.getBeanDescription(String.class);
        assertNotNull("BeanDescription for String must not be null", bdString);
        assertNotSame("BeanDescription for different classes must not be the same instance", bd1, bdString);
    }
}
