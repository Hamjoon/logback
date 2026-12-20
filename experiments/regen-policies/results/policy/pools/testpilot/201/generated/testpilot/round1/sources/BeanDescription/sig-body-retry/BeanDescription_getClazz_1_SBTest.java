package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

/**
 * Fixed test for {@link BeanDescription#getClazz()}.
 *
 * The original test failed because {@link BeanDescription} does not have a
 * single‑argument constructor; it requires the target class plus three maps
 * (getters, setters and other methods).  Supplying empty maps satisfies the
 * constructor contract while still allowing us to verify that {@code getClazz()}
 * returns the class that was passed to the constructor.
 */
public class BeanDescription_getClazz_1_SBTest {

    @Test
    public void testGetClazz() {
        // Arrange: create a BeanDescription for a known class using empty method maps
        Class<?> targetClass = String.class;
        Map<String, Method> getters = Collections.emptyMap();
        Map<String, Method> setters = Collections.emptyMap();
        Map<String, Method> otherMethods = Collections.emptyMap();

        BeanDescription beanDescription = new BeanDescription(
                targetClass,
                getters,
                setters,
                otherMethods
        );

        // Act: retrieve the class via getClazz()
        Class<?> result = beanDescription.getClazz();

        // Assert: the returned class should be exactly the one we supplied
        assertEquals(
                "BeanDescription#getClazz() should return the class supplied to the constructor",
                targetClass,
                result
        );
    }
}
