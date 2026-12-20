package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BeanDescription_getGetter_4_SBTest {

    // Simple bean used for the test
    public static class TestBean {
        private String foo;
        private boolean bar;
        private int baz;

        public String getFoo() {
            return foo;
        }

        public boolean isBar() {
            return bar;
        }

        // No getter for baz (to test missing property)
        public void setBaz(int baz) {
            this.baz = baz;
        }
    }

    @Test
    public void testGetGetter() {
        // Create a BeanDescription for the TestBean class
        BeanDescription beanDesc = new BeanDescription(TestBean.class);

        // Existing property with standard "get" prefix
        Method fooGetter = beanDesc.getGetter("foo");
        assertNotNull("Getter for property 'foo' should not be null", fooGetter);
        assertEquals("getFoo", fooGetter.getName());

        // Existing boolean property with "is" prefix
        Method barGetter = beanDesc.getGetter("bar");
        assertNotNull("Getter for property 'bar' should not be null", barGetter);
        assertEquals("isBar", barGetter.getName());

        // Non‑existent property should return null
        Method missingGetter = beanDesc.getGetter("baz");
        assertNull("Getter for non‑existent property 'baz' should be null", missingGetter);
    }
}
