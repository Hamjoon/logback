package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Test for {@link BeanDescription#getClazz()}.
 */
public class BeanDescription_getClazz_1_SBTest {

    @Test
    public void testGetClazz() throws Exception {
        // BeanDescription does not have a public no‑arg constructor.
        // Use the constructor that accepts a Class argument (it may be package‑private),
        // make it accessible via reflection and instantiate it with a known class.
        Constructor<BeanDescription> ctor = BeanDescription.class
                .getDeclaredConstructor(Class.class);
        ctor.setAccessible(true);
        BeanDescription beanDescription = ctor.newInstance(String.class);

        // Verify that getClazz() returns the class that was supplied to the constructor.
        assertEquals("The returned class should be the one supplied to the constructor",
                String.class, beanDescription.getClazz());
    }
}
