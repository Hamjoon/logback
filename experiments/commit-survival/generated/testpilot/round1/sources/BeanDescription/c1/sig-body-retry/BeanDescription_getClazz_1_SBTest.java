package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class BeanDescription_getClazz_1_SBTest {

    @Test
    public void testGetClazz() {
        // The class we expect BeanDescription to return
        Class<?> expected = java.util.ArrayList.class;

        // Obtain a BeanDescription instance via the public static factory method.
        BeanDescription beanDescription = BeanDescription.getBeanDescription(expected);

        // Verify that getClazz() returns the exact Class object we supplied.
        assertThat(beanDescription.getClazz(), Matchers.sameInstance(expected));
    }
}
