package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_getPropertyName_4_SDTest {

    // Simple bean used only for reflection in the test
    public static class TestBean {
        public String getName() { return null; }
        public void setName(String name) { }

        public boolean isActive() { return false; }
        public void setActive(boolean active) { }

        public String getURL() { return null; }
        public void setURL(String url) { }

        public int getX() { return 0; }
        public void setX(int x) { }

        // Not a bean‑style method – should yield null
        public void foo() { }

        // Invalid getter (no property part) – should yield null
        public String get() { return null; }
        // Invalid setter (no property part) – should yield null
        public void set(String s) { }
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // getters
        Method getName = TestBean.class.getMethod("getName");
        assertEquals("name", BeanUtil.getPropertyName(getName));

        Method getURL = TestBean.class.getMethod("getURL");
        assertEquals("URL", BeanUtil.getPropertyName(getURL));

        Method getX = TestBean.class.getMethod("getX");
        assertEquals("x", BeanUtil.getPropertyName(getX));

        // boolean getter (is)
        Method isActive = TestBean.class.getMethod("isActive");
        assertEquals("active", BeanUtil.getPropertyName(isActive));

        // setters
        Method setName = TestBean.class.getMethod("setName", String.class);
        assertEquals("name", BeanUtil.getPropertyName(setName));

        Method setURL = TestBean.class.getMethod("setURL", String.class);
        assertEquals("URL", BeanUtil.getPropertyName(setURL));

        Method setX = TestBean.class.getMethod("setX", int.class);
        assertEquals("x", BeanUtil.getPropertyName(setX));

        Method setActive = TestBean.class.getMethod("setActive", boolean.class);
        assertEquals("active", BeanUtil.getPropertyName(setActive));

        // non‑bean methods – should return null
        Method foo = TestBean.class.getMethod("foo");
        assertNull(BeanUtil.getPropertyName(foo));

        Method getInvalid = TestBean.class.getMethod("get");
        assertNull(BeanUtil.getPropertyName(getInvalid));

        Method setInvalid = TestBean.class.getMethod("set", String.class);
        assertNull(BeanUtil.getPropertyName(setInvalid));
    }
}
