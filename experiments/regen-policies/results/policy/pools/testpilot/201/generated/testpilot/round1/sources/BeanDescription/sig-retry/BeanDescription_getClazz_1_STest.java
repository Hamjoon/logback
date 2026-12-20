package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescription_getClazz_1_STest {

    @Test
    public void testGetClazz() {
        // Arrange: create a BeanDescription for a known class (String) using empty method maps
        Map<String, Method> emptyMap = Collections.emptyMap();
        BeanDescription beanDescription = new BeanDescription(
                String.class,
                emptyMap,   // getters
                emptyMap,   // setters
                emptyMap    // other methods (e.g., adders)
        );

        // Act: retrieve the class via getClazz()
        Class<?> result = beanDescription.getClazz();

        // Assert: the returned class should be exactly the one we supplied
        assertEquals("BeanDescription#getClazz() should return the original class",
                     String.class, result);
    }
}
