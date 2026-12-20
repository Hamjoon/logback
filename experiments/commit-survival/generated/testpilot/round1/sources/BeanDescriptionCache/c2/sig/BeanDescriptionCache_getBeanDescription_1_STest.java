package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.beans.PropertyDescriptor;
import java.util.Arrays;

/**
 * Tests for {@link BeanDescriptionCache#getBeanDescription(Class)}.
 */
public class BeanDescriptionCache_getBeanDescription_1_STest {

    // Simple JavaBean used for the test
    public static class TestBean {
        private String name;
        private int age;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    @Test
    public void testGetBeanDescription() {
        // First retrieval – should create a BeanDescription
        BeanDescription bd1 = BeanDescriptionCache.getBeanDescription(TestBean.class);
        assertNotNull("BeanDescription should not be null on first call", bd1);

        // Second retrieval – should return the cached instance
        BeanDescription bd2 = BeanDescriptionCache.getBeanDescription(TestBean.class);
        assertSame("BeanDescription should be cached and identical on subsequent calls", bd1, bd2);

        // Verify that the description contains the expected property descriptors
        PropertyDescriptor[] descriptors = bd1.getPropertyDescriptors();
        assertNotNull("Property descriptors array should not be null", descriptors);
        assertTrue("There should be at least one property descriptor",
                descriptors.length > 0);

        boolean hasName = Arrays.stream(descriptors)
                .anyMatch(pd -> "name".equals(pd.getName()));
        boolean hasAge = Arrays.stream(descriptors)
                .anyMatch(pd -> "age".equals(pd.getName()));

        assertTrue("BeanDescription should contain a 'name' property", hasName);
        assertTrue("BeanDescription should contain an 'age' property", hasAge);
    }
}
