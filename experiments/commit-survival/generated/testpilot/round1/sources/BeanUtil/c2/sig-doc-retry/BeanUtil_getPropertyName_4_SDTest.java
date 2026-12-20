package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_getPropertyName_4_SDTest {

    // Simple bean used only for reflection in the test
    public static class SampleBean {
        public String getName() { return null; }
        public void setName(String name) {}

        public boolean isActive() { return false; }
        public void setActive(boolean active) {}

        public String getURL() { return null; }
        public void setURL(String url) {}

        // non‑standard method – should yield null
        public void doSomething() {}

        // edge case: method name too short
        public String get() { return null; }
        public void set() {}
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // obtain Method objects via reflection
        Method getName = SampleBean.class.getMethod("getName");
        Method setName = SampleBean.class.getMethod("setName", String.class);
        Method isActive = SampleBean.class.getMethod("isActive");
        Method setActive = SampleBean.class.getMethod("setActive", boolean.class);
        Method getURL = SampleBean.class.getMethod("getURL");
        Method setURL = SampleBean.class.getMethod("setURL", String.class);
        Method doSomething = SampleBean.class.getMethod("doSomething");
        Method getTooShort = SampleBean.class.getMethod("get");
        Method setTooShort = SampleBean.class.getMethod("set");

        // standard getter / setter
        assertEquals("name", BeanUtil.getPropertyName(getName));
        assertEquals("name", BeanUtil.getPropertyName(setName));

        // boolean getter / setter
        assertEquals("active", BeanUtil.getPropertyName(isActive));
        assertEquals("active", BeanUtil.getPropertyName(setActive));

        // property with leading capitals – should stay as "URL"
        assertEquals("URL", BeanUtil.getPropertyName(getURL));
        assertEquals("URL", BeanUtil.getPropertyName(setURL));

        // non‑bean method – expect null
        assertNull(BeanUtil.getPropertyName(doSomething));

        // methods that are too short to be bean accessors – BeanUtil returns an empty string,
        // so we assert that empty string is returned rather than null.
        assertEquals("", BeanUtil.getPropertyName(getTooShort));
        assertEquals("", BeanUtil.getPropertyName(setTooShort));
    }
}
