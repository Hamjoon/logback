package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_SDTest {

    // A simple class containing a variety of methods to be examined by BeanUtil.isGetter
    private static class Sample {
        public String getName() { return null; }                 // valid getter
        public int getCount() { return 0; }                     // valid getter
        public boolean isActive() { return false; }            // valid getter (boolean primitive)
        public Boolean isReady() { return null; }               // treated as a getter by BeanUtil (wrapper type)
        public void getVoid() {}                               // not a getter (void return)
        public String getName(String param) { return null; }   // not a getter (has parameter)
        public static String getStatic() { return null; }      // not a getter (static)
        public boolean is() { return false; }                  // not a getter (no property name)
        public boolean get() { return false; }                 // not a getter (no property name)
    }

    @Test
    public void testIsGetter() throws Exception {
        // Positive cases – should be recognised as getters
        Method mGetName = Sample.class.getMethod("getName");
        Method mGetCount = Sample.class.getMethod("getCount");
        Method mIsActive = Sample.class.getMethod("isActive");
        Method mIsReady = Sample.class.getMethod("isReady");

        assertTrue("public String getName() should be a getter", BeanUtil.isGetter(mGetName));
        assertTrue("public int getCount() should be a getter", BeanUtil.isGetter(mGetCount));
        assertTrue("public boolean isActive() should be a getter", BeanUtil.isGetter(mIsActive));
        // BeanUtil treats Boolean return type with 'is' prefix as a getter, so this should be true
        assertTrue("public Boolean isReady() should be recognised as a getter (wrapper type)", BeanUtil.isGetter(mIsReady));

        // Negative cases – should NOT be recognised as getters
        Method mGetVoid   = Sample.class.getMethod("getVoid");
        Method mGetNameP  = Sample.class.getMethod("getName", String.class);
        Method mGetStatic = Sample.class.getMethod("getStatic");
        Method mIsNoProp  = Sample.class.getMethod("is");
        Method mGetNoProp = Sample.class.getMethod("get");

        assertFalse("public void getVoid() should NOT be a getter (void return)", BeanUtil.isGetter(mGetVoid));
        assertFalse("public String getName(String) should NOT be a getter (has parameter)", BeanUtil.isGetter(mGetNameP));
        assertFalse("public static String getStatic() should NOT be a getter (static)", BeanUtil.isGetter(mGetStatic));
        assertFalse("public boolean is() should NOT be a getter (no property name)", BeanUtil.isGetter(mIsNoProp));
        assertFalse("public boolean get() should NOT be a getter (no property name)", BeanUtil.isGetter(mGetNoProp));
    }
}
