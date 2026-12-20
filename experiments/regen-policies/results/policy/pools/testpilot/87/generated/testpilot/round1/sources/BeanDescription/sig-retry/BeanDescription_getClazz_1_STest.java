package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

/**
 * Tests the {@link BeanDescription#getClazz()} method.
 *
 * The {@link BeanDescription} constructor requires a {@code Class<?>}
 * together with three maps (property getters, setters and other methods).
 * For the purpose of this test we can safely pass empty maps because we
 * are only interested in the {@code clazz} field.
 */
public class BeanDescription_getClazz_1_STest {

    @Test
    public void testGetClazz() {
        // Prepare empty maps for the constructor
        Map<String, Method> emptyGetters = Collections.emptyMap();
        Map<String, Method> emptySetters = Collections.emptyMap();
        Map<String, Method> emptyMethods = Collections.emptyMap();

        // Test with a standard JDK class
        BeanDescription bdString = new BeanDescription(String.class,
                                                       emptyGetters,
                                                       emptySetters,
                                                       emptyMethods);
        assertEquals("The clazz returned should be String.class",
                     String.class, bdString.getClazz());

        // Test with a custom local class
        class LocalDummy {}
        BeanDescription bdLocal = new BeanDescription(LocalDummy.class,
                                                      emptyGetters,
                                                      emptySetters,
                                                      emptyMethods);
        assertEquals("The clazz returned should be the LocalDummy class",
                     LocalDummy.class, bdLocal.getClazz());
    }
}
