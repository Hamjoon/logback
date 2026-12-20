package ch.qos.logback.core.joran.util.beans;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescription_getClazz_1_STest {

    @Test
    public void testGetClazz() {
        // Arrange: the class we expect to be stored inside BeanDescription
        Class<?> expected = String.class;

        // BeanDescription's constructor requires three maps (property getters, setters, and
        // "other" methods). For this simple test we can safely pass empty maps.
        Map<String, Method> emptyGetters = Collections.emptyMap();
        Map<String, Method> emptySetters = Collections.emptyMap();
        Map<String, Method> emptyOther  = Collections.emptyMap();

        // Act: create the BeanDescription instance and retrieve the stored class
        BeanDescription beanDescription = new BeanDescription(expected, emptyGetters, emptySetters, emptyOther);
        Class<?> actual = beanDescription.getClazz();

        // Assert: the returned class should be the exact same instance that was supplied
        assertSame("The returned class should be the same as the one provided to the constructor",
                expected, actual);
    }
}
