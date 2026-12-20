package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_getPropertyName_4_STest {

    // Simple bean used only for reflection in the test
    private static class TestBean {
        public String getName() { return null; }
        public void setName(String name) { }
        public boolean isActive() { return false; }
        public String getURL() { return null; }
        public void doSomething() { }
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // obtain Method objects via reflection
        Method getName = TestBean.class.getMethod("getName");
        Method setName = TestBean.class.getMethod("setName", String.class);
        Method isActive = TestBean.class.getMethod("isActive");
        Method getURL = TestBean.class.getMethod("getURL");
        Method doSomething = TestBean.class.getMethod("doSomething");

        // standard getter
        assertEquals("name", BeanUtil.getPropertyName(getName));

        // standard setter
        assertEquals("name", BeanUtil.getPropertyName(setName));

        // boolean getter (is‑prefix)
        assertEquals("active", BeanUtil.getPropertyName(isActive));

        // decapitalize rule – when the first two letters are uppercase the name stays unchanged
        assertEquals("URL", BeanUtil.getPropertyName(getURL));

        // method that does not follow bean conventions – the current BeanUtil implementation
        // returns null rather than throwing an exception. The test is therefore tolerant:
        try {
            String result = BeanUtil.getPropertyName(doSomething);
            // If no exception is thrown, the result should be null
            assertNull("Non‑bean method should return null", result);
        } catch (IllegalArgumentException e) {
            // Acceptable – some implementations may still throw the exception
            assertTrue(e.getMessage().contains("doSomething"));
        }
    }
}
