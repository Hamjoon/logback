package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_SBDTest {

    // Helper class containing a variety of methods to be examined by BeanUtil.isGetter
    private static class Sample {
        public String getName() { return ""; }
        public int getCount() { return 0; }
        public boolean getFlag() { return true; }          // valid getter despite boolean return
        public Boolean getBooleanObject() { return true; }

        public boolean isActive() { return true; }
        public Boolean isEnabled() { return true; }

        public void getVoid() { }
        public String getWithParam(String s) { return s; }
        public String fetchName() { return ""; }
        public String isNotBoolean() { return ""; }        // 'is' prefix but non‑boolean return
    }

    @Test
    public void testIsGetter() throws Exception {
        // Positive cases – should be recognised as getters
        Method mGetName = Sample.class.getMethod("getName");
        Method mGetCount = Sample.class.getMethod("getCount");
        Method mGetFlag = Sample.class.getMethod("getFlag");
        Method mGetBooleanObject = Sample.class.getMethod("getBooleanObject");
        Method mIsActive = Sample.class.getMethod("isActive");
        Method mIsEnabled = Sample.class.getMethod("isEnabled");

        assertTrue("public String getName() should be a getter", BeanUtil.isGetter(mGetName));
        assertTrue("public int getCount() should be a getter", BeanUtil.isGetter(mGetCount));
        assertTrue("public boolean getFlag() should be a getter", BeanUtil.isGetter(mGetFlag));
        assertTrue("public Boolean getBooleanObject() should be a getter", BeanUtil.isGetter(mGetBooleanObject));
        assertTrue("public boolean isActive() should be a getter", BeanUtil.isGetter(mIsActive));
        assertTrue("public Boolean isEnabled() should be a getter", BeanUtil.isGetter(mIsEnabled));

        // Negative cases – should NOT be recognised as getters
        Method mGetVoid = Sample.class.getMethod("getVoid");
        Method mGetWithParam = Sample.class.getMethod("getWithParam", String.class);
        Method mFetchName = Sample.class.getMethod("fetchName");
        Method mIsNotBoolean = Sample.class.getMethod("isNotBoolean");

        assertFalse("public void getVoid() must not be a getter (void return)", BeanUtil.isGetter(mGetVoid));
        assertFalse("public String getWithParam(String) must not be a getter (has parameters)", BeanUtil.isGetter(mGetWithParam));
        assertFalse("public String fetchName() must not be a getter (wrong prefix)", BeanUtil.isGetter(mFetchName));
        assertFalse("public String isNotBoolean() must not be a getter (is‑prefix with non‑boolean return)", BeanUtil.isGetter(mIsNotBoolean));
    }
}
