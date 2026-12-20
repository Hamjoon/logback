package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_SBDTest {

    // Helper class containing a variety of methods to be inspected by BeanUtil.isGetter
    private static class Sample {
        public String getName() { return "name"; }
        public int getAge() { return 30; }
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }

        public void getVoid() { }
        public String getWithParam(String p) { return p; }
        public String fetchData() { return "data"; }
        public String isName() { return "isName"; } // 'is' prefix but non‑boolean return
    }

    @Test
    public void testIsGetter() throws Exception {
        // Positive cases – should be recognised as getters
        Method mGetName = Sample.class.getMethod("getName");
        Method mGetAge = Sample.class.getMethod("getAge");
        Method mIsActive = Sample.class.getMethod("isActive");
        Method mIsEnabled = Sample.class.getMethod("isEnabled");

        assertTrue("getName() should be a getter", BeanUtil.isGetter(mGetName));
        assertTrue("getAge() should be a getter", BeanUtil.isGetter(mGetAge));
        assertTrue("isActive() should be a getter", BeanUtil.isGetter(mIsActive));
        assertTrue("isEnabled() should be a getter", BeanUtil.isGetter(mIsEnabled));

        // Negative cases – should NOT be recognised as getters
        Method mGetVoid = Sample.class.getMethod("getVoid");
        Method mGetWithParam = Sample.class.getMethod("getWithParam", String.class);
        Method mFetchData = Sample.class.getMethod("fetchData");
        Method mIsName = Sample.class.getMethod("isName");

        assertFalse("getVoid() returns void and should not be a getter", BeanUtil.isGetter(mGetVoid));
        assertFalse("getWithParam(String) has parameters and should not be a getter", BeanUtil.isGetter(mGetWithParam));
        assertFalse("fetchData() does not start with get/is and should not be a getter", BeanUtil.isGetter(mFetchData));
        assertFalse("isName() returns non‑boolean and should not be a getter", BeanUtil.isGetter(mIsName));
    }
}
