package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescription_getSetter_5_STest {

    // Simple bean used for the test
    public static class TestBean {
        private String foo;
        private int count;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public void setCount(int count) {
            this.count = count;
        }

        // No setter for 'missing' property
    }

    @Test
    public void testGetSetter() {
        // BeanDescription expects three maps (getters, setters, and property descriptors).
        // For the purpose of this test we can safely provide empty maps – the class will
        // lazily populate them via reflection.
        BeanDescription bd = new BeanDescription(
                TestBean.class,
                Collections.<String, Method>emptyMap(),
                Collections.<String, Method>emptyMap(),
                Collections.<String, Method>emptyMap()
        );

        // Existing property – should return the correct Method
        Method fooSetter = bd.getSetter("foo");
        assertNotNull("Setter for property 'foo' should not be null", fooSetter);
        assertEquals("setFoo", fooSetter.getName());
        assertEquals(TestBean.class, fooSetter.getDeclaringClass());

        // Existing property with different case – BeanDescription is case‑insensitive
        Method countSetter = bd.getSetter("CoUnT");
        assertNotNull("Setter for property 'CoUnT' should not be null", countSetter);
        assertEquals("setCount", countSetter.getName());

        // Non‑existent property – should return null
        Method missingSetter = bd.getSetter("missing");
        assertNull("Setter for unknown property should be null", missingSetter);
    }
}
