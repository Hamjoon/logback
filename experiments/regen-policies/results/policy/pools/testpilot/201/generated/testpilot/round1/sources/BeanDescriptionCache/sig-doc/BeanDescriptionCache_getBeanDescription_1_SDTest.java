package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescriptionCache_getBeanDescription_1_SDTest {

    @Test
    public void testGetBeanDescription() {
        // Create a fresh cache instance
        BeanDescriptionCache cache = new BeanDescriptionCache();

        // First request for java.lang.String – should create a new BeanDescription
        BeanDescriptionCache.BeanDescription stringDesc1 = cache.getBeanDescription(String.class);
        assertNotNull("BeanDescription for String must not be null", stringDesc1);

        // Second request for the same class – must return the cached instance
        BeanDescriptionCache.BeanDescription stringDesc2 = cache.getBeanDescription(String.class);
        assertSame("BeanDescription for the same class should be cached", stringDesc1, stringDesc2);

        // Define a different class to test that a new BeanDescription is created
        class Dummy {}
        BeanDescriptionCache.BeanDescription dummyDesc1 = cache.getBeanDescription(Dummy.class);
        assertNotNull("BeanDescription for Dummy must not be null", dummyDesc1);
        assertNotSame("BeanDescription for different classes must not be the same instance",
                stringDesc1, dummyDesc1);

        // Subsequent request for Dummy must return the cached instance
        BeanDescriptionCache.BeanDescription dummyDesc2 = cache.getBeanDescription(Dummy.class);
        assertSame("BeanDescription for Dummy should be cached", dummyDesc1, dummyDesc2);
    }
}
