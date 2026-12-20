package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_getPropertyName_4_STest {

    // Helper class containing a variety of bean‑style and non‑bean methods.
    private static class Sample {
        public String getName() { return null; }
        public void setName(String name) { }
        public boolean isActive() { return false; }
        public String getURL() { return null; }          // capitalised property
        public void doSomething() { }                    // not a bean method
        public static String getStatic() { return null; } // static getter (still a bean getter)
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // getter
        Method getName = Sample.class.getMethod("getName");
        assertEquals("name", BeanUtil.getPropertyName(getName));

        // setter
        Method setName = Sample.class.getMethod("setName", String.class);
        assertEquals("name", BeanUtil.getPropertyName(setName));

        // boolean is‑getter
        Method isActive = Sample.class.getMethod("isActive");
        assertEquals("active", BeanUtil.getPropertyName(isActive));

        // property with leading capitals – Introspector.decapitalize leaves "URL" unchanged
        Method getURL = Sample.class.getMethod("getURL");
        assertEquals("URL", BeanUtil.getPropertyName(getURL));

        // non‑bean method should yield null
        Method doSomething = Sample.class.getMethod("doSomething");
        assertNull(BeanUtil.getPropertyName(doSomething));

        // static getter is still treated as a bean getter
        Method getStatic = Sample.class.getMethod("getStatic");
        assertEquals("static", BeanUtil.getPropertyName(getStatic));
    }
}
