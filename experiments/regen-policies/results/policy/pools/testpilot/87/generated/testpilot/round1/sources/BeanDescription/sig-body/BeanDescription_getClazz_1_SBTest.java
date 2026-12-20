package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link BeanDescription#getClazz()}.
 */
public class BeanDescription_getClazz_1_SBTest {

    @Test
    public void testGetClazz() throws Exception {
        // Create a BeanDescription instance using the no‑arg constructor.
        BeanDescription beanDescription = BeanDescription.class
                .getDeclaredConstructor()
                .newInstance();

        // Inject a known class into the private 'clazz' field.
        Field clazzField = BeanDescription.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        clazzField.set(beanDescription, String.class);

        // Verify that getClazz() returns the injected class.
        assertEquals("The returned class should be the one set via reflection",
                String.class, beanDescription.getClazz());
    }
}
