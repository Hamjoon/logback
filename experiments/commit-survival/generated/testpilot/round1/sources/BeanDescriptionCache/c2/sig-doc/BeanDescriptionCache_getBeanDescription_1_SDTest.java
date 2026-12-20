package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class BeanDescriptionCache_getBeanDescription_1_SDTest {

    @Test
    public void testGetBeanDescription() throws Exception {
        // Arrange – create a cache and give it a (mock) context so that any internal logging does not fail
        BeanDescriptionCache cache = new BeanDescriptionCache();
        Context mockContext = Mockito.mock(Context.class);
        cache.setContext(mockContext);

        // Act – request a BeanDescription for the same class twice
        Object descForStringFirst = cache.getBeanDescription(String.class);
        Object descForStringSecond = cache.getBeanDescription(String.class);

        // Assert – the two calls must return the *same* instance (cached)
        assertSame("BeanDescription should be cached for the same class", descForStringFirst, descForStringSecond);

        // Act – request a BeanDescription for a different class
        Object descForInteger = cache.getBeanDescription(Integer.class);

        // Assert – a different class must yield a different BeanDescription instance
        assertNotSame("Different classes must have different BeanDescriptions", descForStringFirst, descForInteger);

        // Additional sanity check – the BeanDescription should expose the bean class it describes.
        // The concrete BeanDescription class in Logback provides a getBeanClass() method.
        // We use reflection to keep the test independent of the concrete type.
        java.lang.reflect.Method getBeanClassMethod = descForStringFirst.getClass().getMethod("getBeanClass");
        Class<?> describedClass = (Class<?>) getBeanClassMethod.invoke(descForStringFirst);
        assertEquals("BeanDescription must report the correct bean class", String.class, describedClass);
    }
}
