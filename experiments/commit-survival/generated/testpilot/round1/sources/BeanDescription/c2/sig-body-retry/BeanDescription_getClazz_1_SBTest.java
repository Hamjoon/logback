package ch.qos.logback.core.joran.util.beans;

import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescription_getClazz_1_SBTest {

    // A simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testGetClazz() {
        // Arrange: create a BeanDescription for a known class.
        // The BeanDescription constructor requires three additional maps,
        // which we can safely provide as empty maps for this test.
        Class<?> expected = Dummy.class;
        Map<String, java.lang.reflect.Method> emptyMap = Collections.emptyMap();
        BeanDescription beanDescription = new BeanDescription(
                expected,
                emptyMap,   // getters
                emptyMap,   // setters
                emptyMap    // other methods
        );

        // Act: retrieve the class via getClazz()
        Class<?> actual = beanDescription.getClazz();

        // Assert: the returned class must be the same instance as the one supplied
        assertSame(
                "BeanDescription#getClazz() should return the exact class supplied to the constructor",
                expected,
                actual
        );
    }
}
