package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_SBDTest {

    // A simple bean with a variety of methods to exercise BeanUtil.isGetter
    static class TestBean {
        public String getName() { return "test"; }
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }
        public int getNumber() { return 42; }
        public void getVoid() { }
        public String getWithParam(String p) { return p; }
        public String isNotBoolean() { return "no"; }
        public String someOther() { return "other"; }
    }

    @Test
    public void testIsGetter() throws Exception {
        // Obtain Method objects via reflection
        Method getName = TestBean.class.getMethod("getName");
        Method isActive = TestBean.class.getMethod("isActive");
        Method isEnabled = TestBean.class.getMethod("isEnabled");
        Method getNumber = TestBean.class.getMethod("getNumber");
        Method getVoid = TestBean.class.getMethod("getVoid");
        Method getWithParam = TestBean.class.getMethod("getWithParam", String.class);
        Method isNotBoolean = TestBean.class.getMethod("isNotBoolean");
        Method someOther = TestBean.class.getMethod("someOther");

        // Positive cases – should be recognised as getters
        assertTrue("getName() should be a getter", BeanUtil.isGetter(getName));
        assertTrue("isActive() should be a getter (boolean primitive)", BeanUtil.isGetter(isActive));
        assertTrue("isEnabled() should be a getter (Boolean wrapper)", BeanUtil.isGetter(isEnabled));
        assertTrue("getNumber() should be a getter (non‑boolean return)", BeanUtil.isGetter(getNumber));

        // Negative cases – should NOT be recognised as getters
        assertFalse("getVoid() returns void and must not be a getter", BeanUtil.isGetter(getVoid));
        assertFalse("getWithParam(String) has a parameter and must not be a getter", BeanUtil.isGetter(getWithParam));
        assertFalse("isNotBoolean() returns non‑boolean and must not be a getter", BeanUtil.isGetter(isNotBoolean));
        assertFalse("someOther() lacks getter prefix and must not be a getter", BeanUtil.isGetter(someOther));
    }
}
