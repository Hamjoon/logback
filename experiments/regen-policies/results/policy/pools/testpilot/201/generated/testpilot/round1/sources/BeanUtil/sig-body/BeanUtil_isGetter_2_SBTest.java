package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_SBTest {

    // Simple bean used only for reflection in the test
    static class TestBean {
        public String getName() { return ""; }
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }

        // Not a getter – returns void
        public void getVoid() {}

        // Not a getter – has a parameter
        public String getWithParam(String p) { return ""; }

        // Not a getter – setter pattern
        public void setName(String name) {}

        // Starts with "is" but does not return a boolean type
        public int isNumber() { return 5; }
    }

    @Test
    public void testIsGetter() throws Exception {
        Method mGetName      = TestBean.class.getMethod("getName");
        Method mIsActive     = TestBean.class.getMethod("isActive");
        Method mIsEnabled    = TestBean.class.getMethod("isEnabled");
        Method mGetVoid      = TestBean.class.getMethod("getVoid");
        Method mGetWithParam = TestBean.class.getMethod("getWithParam", String.class);
        Method mSetName      = TestBean.class.getMethod("setName", String.class);
        Method mIsNumber     = TestBean.class.getMethod("isNumber");

        // Positive cases – should be recognised as getters
        assertTrue(BeanUtil.isGetter(mGetName));
        assertTrue(BeanUtil.isGetter(mIsActive));
        assertTrue(BeanUtil.isGetter(mIsEnabled));

        // Negative cases – should NOT be recognised as getters
        assertFalse(BeanUtil.isGetter(mGetVoid));        // void return type
        assertFalse(BeanUtil.isGetter(mGetWithParam));   // has parameters
        assertFalse(BeanUtil.isGetter(mSetName));        // not a getter prefix
        assertFalse(BeanUtil.isGetter(mIsNumber));      // "is" prefix but non‑boolean return
    }
}
