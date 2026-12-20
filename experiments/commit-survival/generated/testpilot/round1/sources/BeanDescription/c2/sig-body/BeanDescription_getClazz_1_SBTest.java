package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescription_getClazz_1_SBTest {

    // A simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testGetClazz() {
        // Arrange: create a BeanDescription for a known class
        Class<?> expected = Dummy.class;
        BeanDescription beanDescription = new BeanDescription(expected);

        // Act: retrieve the class via getClazz()
        Class<?> actual = beanDescription.getClazz();

        // Assert: the returned class must be the same instance as the one supplied
        assertSame("BeanDescription#getClazz() should return the exact class supplied to the constructor",
                expected, actual);
    }
}
