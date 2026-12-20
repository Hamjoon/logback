package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;

public class BeanDescription_getClazz_1_SBTest {

    @Test
    public void testGetClazz() throws Exception {
        // The class we expect BeanDescription to return
        Class<?> expected = ArrayList.class;

        BeanDescription beanDescription;

        // Try to use a public (or package‑private) constructor that accepts a Class argument.
        // If such a constructor does not exist, fall back to a no‑arg constructor and set the
        // private 'clazz' field via reflection.
        try {
            Constructor<BeanDescription> ctor = BeanDescription.class.getDeclaredConstructor(Class.class);
            ctor.setAccessible(true);
            beanDescription = ctor.newInstance(expected);
        } catch (NoSuchMethodException nsme) {
            Constructor<BeanDescription> ctor = BeanDescription.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            beanDescription = ctor.newInstance();

            Field clazzField = BeanDescription.class.getDeclaredField("clazz");
            clazzField.setAccessible(true);
            clazzField.set(beanDescription, expected);
        }

        // Verify that getClazz() returns the exact Class object we supplied.
        assertThat(beanDescription.getClazz(), Matchers.sameInstance(expected));
    }
}
