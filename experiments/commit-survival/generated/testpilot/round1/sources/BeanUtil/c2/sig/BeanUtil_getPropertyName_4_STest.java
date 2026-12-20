package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanUtil#getPropertyName(Method)}.
 */
public class BeanUtil_getPropertyName_4_STest {

    // Helper class containing a variety of bean‑style methods.
    private static class SampleBean {
        public String getName() { return null; }
        public boolean isActive() { return false; }
        public void setValue(int v) {}
        public String getURL() { return null; }   // special case: acronym
        public void doSomething() {}
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // obtain Method objects via reflection
        Method getName = SampleBean.class.getMethod("getName");
        Method isActive = SampleBean.class.getMethod("isActive");
        Method setValue = SampleBean.class.getMethod("setValue", int.class);
        Method getURL = SampleBean.class.getMethod("getURL");
        Method doSomething = SampleBean.class.getMethod("doSomething");

        // verify the property names derived by BeanUtil
        assertEquals("name", BeanUtil.getPropertyName(getName));
        assertEquals("active", BeanUtil.getPropertyName(isActive));
        assertEquals("value", BeanUtil.getPropertyName(setValue));
        // According to the JavaBeans decapitalize rule, "URL" stays "URL"
        assertEquals("URL", BeanUtil.getPropertyName(getURL));
        // Non‑bean method should yield null
        assertNull(BeanUtil.getPropertyName(doSomething));
    }
}
