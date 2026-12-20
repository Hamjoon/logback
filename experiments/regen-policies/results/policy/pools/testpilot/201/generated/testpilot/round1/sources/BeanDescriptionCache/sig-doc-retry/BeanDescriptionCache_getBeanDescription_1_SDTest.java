package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class BeanDescriptionCache_getBeanDescription_1_SDTest {

    @Test
    public void testGetBeanDescription() {
        // BeanDescriptionCache now requires a Context instance
        Context context = new ContextBase();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);

        // First request for java.lang.String – should create a new description
        Object stringDesc1 = cache.getBeanDescription(String.class);
        assertNotNull("Bean description for String must not be null", stringDesc1);

        // Second request for the same class – must return the cached instance
        Object stringDesc2 = cache.getBeanDescription(String.class);
        assertSame("Bean description for the same class should be cached", stringDesc1, stringDesc2);

        // Define a different class to test that a new description is created
        class Dummy {}
        Object dummyDesc1 = cache.getBeanDescription(Dummy.class);
        assertNotNull("Bean description for Dummy must not be null", dummyDesc1);
        assertNotSame("Bean description for different classes must not be the same instance",
                stringDesc1, dummyDesc1);

        // Subsequent request for Dummy must return the cached instance
        Object dummyDesc2 = cache.getBeanDescription(Dummy.class);
        assertSame("Bean description for Dummy should be cached", dummyDesc1, dummyDesc2);
    }
}
