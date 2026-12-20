package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_STest {

    @Test
    public void testIsGetter() throws Exception {
        // Sample class with a variety of methods to exercise BeanUtil.isGetter
        class Sample {
            public String getName() { return ""; }                 // valid getter
            public boolean isActive() { return true; }            // valid boolean getter
            public void getVoid() {}                              // returns void -> not a getter
            public String getWithParam(String p) { return p; }    // has parameter -> not a getter
            private String getPrivate() { return ""; }           // non‑public -> still a getter according to BeanUtil
            public static String getStatic() { return ""; }      // static -> not a getter
            public String notGetter() { return ""; }             // does not follow get/is pattern
        }

        Method mGetName      = Sample.class.getMethod("getName");
        Method mIsActive     = Sample.class.getMethod("isActive");
        Method mGetVoid      = Sample.class.getMethod("getVoid");
        Method mGetWithParam = Sample.class.getMethod("getWithParam", String.class);
        Method mGetPrivate   = Sample.class.getDeclaredMethod("getPrivate");
        Method mGetStatic    = Sample.class.getMethod("getStatic");
        Method mNotGetter    = Sample.class.getMethod("notGetter");

        // Positive cases
        assertTrue("public String getName() should be recognised as a getter", BeanUtil.isGetter(mGetName));
        assertTrue("public boolean isActive() should be recognised as a getter", BeanUtil.isGetter(mIsActive));
        assertTrue("private String getPrivate() is still a getter according to BeanUtil", BeanUtil.isGetter(mGetPrivate));

        // Negative cases
        assertFalse("public void getVoid() returns void, should NOT be a getter", BeanUtil.isGetter(mGetVoid));
        assertFalse("public String getWithParam(String) has a parameter, should NOT be a getter", BeanUtil.isGetter(mGetWithParam));
        assertFalse("public static String getStatic() is static, should NOT be a getter", BeanUtil.isGetter(mGetStatic));
        assertFalse("public String notGetter() does not follow getter naming, should NOT be a getter", BeanUtil.isGetter(mNotGetter));
    }
}
