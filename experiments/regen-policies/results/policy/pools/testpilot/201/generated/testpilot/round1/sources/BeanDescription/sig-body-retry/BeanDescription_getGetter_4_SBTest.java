package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanDescription_getGetter_4_SBTest {

    @Test
    public void testGetGetter() {
        // A simple bean with a standard getter and a boolean "is" getter
        class TestBean {
            private String foo;
            private boolean bar;

            public String getFoo() {
                return foo;
            }

            public boolean isBar() {
                return bar;
            }
        }

        // BeanDescription provides a static factory method for obtaining an instance.
        BeanDescription beanDescription = BeanDescription.getBeanDescription(TestBean.class);

        // Verify that the getter for "foo" is correctly resolved
        Method fooGetter = beanDescription.getGetter("foo");
        assertNotNull("Getter for property 'foo' should not be null", fooGetter);
        assertEquals("getFoo", fooGetter.getName());

        // Verify that the boolean getter for "bar" is correctly resolved (uses "is" prefix)
        Method barGetter = beanDescription.getGetter("bar");
        assertNotNull("Getter for property 'bar' should not be null", barGetter);
        assertEquals("isBar", barGetter.getName());

        // Verify that a non‑existent property returns null
        assertNull("Getter for unknown property should be null", beanDescription.getGetter("baz"));
    }
}
