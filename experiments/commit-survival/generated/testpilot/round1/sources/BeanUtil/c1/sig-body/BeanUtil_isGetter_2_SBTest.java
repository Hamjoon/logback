package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isGetter_2_SBTest {

    // Helper class containing a variety of method signatures to exercise BeanUtil.isGetter
    static class Sample {
        public String getName() { return ""; }                     // valid getter
        public boolean isActive() { return true; }                // valid boolean getter (primitive)
        public Boolean isEnabled() { return Boolean.TRUE; }       // valid boolean getter (wrapper)
        public int getCount(int x) { return x; }                  // has parameter -> not a getter
        public void getVoid() {}                                  // void return -> not a getter
        public String fetchName() { return ""; }                  // name does not start with get/is
        public String isString() { return ""; }                   // starts with "is" but non‑boolean return
    }

    @Test
    public void testIsGetter() throws Exception {
        // Positive cases
        Method mGetName = Sample.class.getMethod("getName");
        assertTrue("public String getName() should be recognised as a getter", BeanUtil.isGetter(mGetName));

        Method mIsActive = Sample.class.getMethod("isActive");
        assertTrue("public boolean isActive() should be recognised as a boolean getter", BeanUtil.isGetter(mIsActive));

        Method mIsEnabled = Sample.class.getMethod("isEnabled");
        assertTrue("public Boolean isEnabled() should be recognised as a boolean getter", BeanUtil.isGetter(mIsEnabled));

        // Negative cases
        Method mGetCount = Sample.class.getMethod("getCount", int.class);
        assertFalse("public int getCount(int) has parameters and should not be a getter", BeanUtil.isGetter(mGetCount));

        Method mGetVoid = Sample.class.getMethod("getVoid");
        assertFalse("public void getVoid() returns void and should not be a getter", BeanUtil.isGetter(mGetVoid));

        Method mFetchName = Sample.class.getMethod("fetchName");
        assertFalse("public String fetchName() does not start with get/is and should not be a getter", BeanUtil.isGetter(mFetchName));

        Method mIsString = Sample.class.getMethod("isString");
        assertFalse("public String isString() starts with 'is' but does not return boolean and should not be a getter", BeanUtil.isGetter(mIsString));
    }
}
