package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescriptionCache_getBeanDescription_1_SBDTest {

    @Test
    public void testGetBeanDescription() {
        // Create a fresh cache instance
        BeanDescriptionCache cache = new BeanDescriptionCache();

        // First request for a class should create a new BeanDescription
        BeanDescription descForStringFirst = cache.getBeanDescription(String.class);
        assertNotNull("First description for String should not be null", descForStringFirst);
        assertTrue("Returned object should be a BeanDescription", descForStringFirst instanceof BeanDescription);

        // Second request for the same class should return the cached instance
        BeanDescription descForStringSecond = cache.getBeanDescription(String.class);
        assertSame("Second description for String should be the same instance as the first",
                descForStringFirst, descForStringSecond);

        // Request for a different class should yield a different BeanDescription instance
        BeanDescription descForInteger = cache.getBeanDescription(Integer.class);
        assertNotNull("Description for Integer should not be null", descForInteger);
        assertNotSame("Description for Integer should not be the same as that for String",
                descForStringFirst, descForInteger);
    }
}
