package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanDescription_getSetter_5_SBTest {

    // Simple bean used for testing BeanDescription#getSetter
    public static class TestBean {
        private String foo;
        private int bar;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public void setBar(int bar) {
            this.bar = bar;
        }
    }

    @Test
    public void testGetSetter() {
        BeanDescription beanDescription = new BeanDescription(TestBean.class);

        // Existing property "foo"
        Method fooSetter = beanDescription.getSetter("foo");
        assertNotNull("Setter for property 'foo' should not be null", fooSetter);
        assertEquals("setFoo", fooSetter.getName());
        assertArrayEquals(new Class<?>[]{String.class}, fooSetter.getParameterTypes());

        // Existing property "bar"
        Method barSetter = beanDescription.getSetter("bar");
        assertNotNull("Setter for property 'bar' should not be null", barSetter);
        assertEquals("setBar", barSetter.getName());
        assertArrayEquals(new Class<?>[]{int.class}, barSetter.getParameterTypes());

        // Non‑existent property should return null
        Method missingSetter = beanDescription.getSetter("baz");
        assertNull("Setter for unknown property 'baz' should be null", missingSetter);
    }
}
