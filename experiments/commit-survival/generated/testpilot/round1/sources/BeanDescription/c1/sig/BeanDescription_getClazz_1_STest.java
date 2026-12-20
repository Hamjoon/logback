package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescription_getClazz_1_STest {

    @Test
    public void testGetClazz() {
        // Arrange: create a BeanDescription for a known class
        BeanDescription beanDescription = new BeanDescription(String.class);

        // Act: retrieve the class via getClazz()
        Class<?> clazz = beanDescription.getClazz();

        // Assert: the returned class should be exactly the one we supplied
        assertSame("BeanDescription#getClazz() should return the class supplied to the constructor",
                String.class, clazz);
    }
}
