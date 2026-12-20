package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_getPropertyName_4_STest {

    // Sample class with typical bean methods and a non‑bean method
    private static class Sample {
        public String getName() { return null; }
        public void setName(String name) { }
        public boolean isActive() { return false; }
        public void doSomething() { }
    }

    @Test
    public void testGetPropertyName() throws Exception {
        Method getter = Sample.class.getMethod("getName");
        Method setter = Sample.class.getMethod("setName", String.class);
        Method isMethod = Sample.class.getMethod("isActive");
        Method other = Sample.class.getMethod("doSomething");

        // Verify property name extraction for getter, setter and boolean 'is' method
        assertEquals("name", BeanUtil.getPropertyName(getter));
        assertEquals("name", BeanUtil.getPropertyName(setter));
        assertEquals("active", BeanUtil.getPropertyName(isMethod));

        // Non‑bean method should yield null
        assertNull(BeanUtil.getPropertyName(other));
    }
}
