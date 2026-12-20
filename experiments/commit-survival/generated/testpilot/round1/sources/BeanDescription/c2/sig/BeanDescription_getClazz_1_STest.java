package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescription_getClazz_1_STest {

    @Test
    public void testGetClazz() {
        Class<?> expected = String.class;
        BeanDescription beanDescription = new BeanDescription(expected);
        Class<?> actual = beanDescription.getClazz();
        assertSame("The returned class should be the same as the one provided to the constructor", expected, actual);
    }
}
