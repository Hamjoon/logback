package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BeanUtil_getPropertyName_4_SDTest {

    // Simple bean used only for reflection in the test
    private static class SampleBean {
        public String getName() { return null; }
        public void setName(String name) { }
        public boolean isActive() { return false; }
        public String getURL() { return null; }
        public void setX(int x) { }
        public String get() { return null; }                     // not a bean getter
        public void setSomething(String s, int i) { }           // not a standard setter
    }

    @Test
    public void testGetPropertyName() throws Exception {
        Class<?> clazz = SampleBean.class;

        // standard getter
        Method getName = clazz.getMethod("getName");
        assertEquals("name", BeanUtil.getPropertyName(getName));

        // standard setter
        Method setName = clazz.getMethod("setName", String.class);
        assertEquals("name", BeanUtil.getPropertyName(setName));

        // boolean 'is' getter
        Method isActive = clazz.getMethod("isActive");
        assertEquals("active", BeanUtil.getPropertyName(isActive));

        // getter with all‑caps property (URL) – should stay capitalised per JavaBeans spec
        Method getURL = clazz.getMethod("getURL");
        assertEquals("URL", BeanUtil.getPropertyName(getURL));

        // setter for single‑letter property
        Method setX = clazz.getMethod("setX", int.class);
        assertEquals("x", BeanUtil.getPropertyName(setX));

        // method that looks like a getter but has no property part – expect empty string
        Method get = clazz.getMethod("get");
        assertEquals("", BeanUtil.getPropertyName(get));

        // setter with more than one parameter – not a standard bean setter, expect null
        Method setSomething = clazz.getMethod("setSomething", String.class, int.class);
        assertThat(BeanUtil.getPropertyName(setSomething), nullValue());
    }
}
