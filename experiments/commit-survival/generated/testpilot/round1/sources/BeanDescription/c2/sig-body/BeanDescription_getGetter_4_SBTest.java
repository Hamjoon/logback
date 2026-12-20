package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BeanDescription_getGetter_4_SBTest {

    // Simple bean used for the test
    public static class TestBean {
        private String foo;

        public String getFoo() {
            return foo;
        }

        // not a getter – should not be returned
        public void setFoo(String foo) {
            this.foo = foo;
        }
    }

    @Test
    public void testGetGetter() {
        // Create a BeanDescription for the TestBean class
        BeanDescription beanDescription = new BeanDescription(TestBean.class);

        // Existing property – should return the corresponding getter method
        Method getter = beanDescription.getGetter("foo");
        assertNotNull("Getter for property 'foo' should not be null", getter);
        assertEquals("Getter method name should be 'getFoo'", "getFoo", getter.getName());

        // Non‑existent property – should return null
        Method missingGetter = beanDescription.getGetter("nonExistent");
        assertNull("Getter for a non‑existent property should be null", missingGetter);
    }
}
