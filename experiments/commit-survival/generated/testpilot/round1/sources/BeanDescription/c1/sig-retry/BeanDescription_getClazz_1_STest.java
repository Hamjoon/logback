package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanDescription_getClazz_1_STest {

    @Test
    public void testGetClazz() {
        // Arrange: create a BeanDescription for a known class.
        // The BeanDescription constructor expects the target class plus three maps
        // (property getters, setters and other methods). For this simple test we can
        // safely pass empty maps because we only verify the stored class.
        Class<?> targetClass = String.class;
        Map<String, Method> getters = Collections.emptyMap();
        Map<String, Method> setters = Collections.emptyMap();
        Map<String, Method> others = Collections.emptyMap();

        BeanDescription beanDescription = new BeanDescription(targetClass, getters, setters, others);

        // Act: retrieve the class via getClazz()
        Class<?> clazz = beanDescription.getClazz();

        // Assert: the returned class should be exactly the one we supplied
        assertSame(
                "BeanDescription#getClazz() should return the class supplied to the constructor",
                String.class,
                clazz
        );
    }
}
