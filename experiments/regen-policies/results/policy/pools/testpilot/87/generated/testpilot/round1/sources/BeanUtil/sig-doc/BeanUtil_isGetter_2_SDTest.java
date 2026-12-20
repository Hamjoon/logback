package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_SDTest {

    // Helper class containing a variety of methods to be inspected.
    private static class SampleBean {
        public String getName() { return ""; }                 // valid getter
        public boolean isActive() { return true; }            // valid boolean getter
        public int get() { return 0; }                         // invalid: no property name
        public String getValue(int i) { return ""; }          // invalid: has parameters
        public void getVoid() {}                               // invalid: void return
        public boolean isReady(String s) { return false; }    // invalid: has parameters
        public static String getStatic() { return ""; }       // invalid: static method
    }

    @Test
    public void testIsGetter() throws Exception {
        // Valid getters
        Method mGetName = SampleBean.class.getMethod("getName");
        Method mIsActive = SampleBean.class.getMethod("isActive");
        assertTrue("public String getName() should be recognized as a getter", BeanUtil.isGetter(mGetName));
        assertTrue("public boolean isActive() should be recognized as a getter", BeanUtil.isGetter(mIsActive));

        // Invalid getters
        Method mGet = SampleBean.class.getMethod("get");
        Method mGetValue = SampleBean.class.getMethod("getValue", int.class);
        Method mGetVoid = SampleBean.class.getMethod("getVoid");
        Method mIsReady = SampleBean.class.getMethod("isReady", String.class);
        Method mGetStatic = SampleBean.class.getMethod("getStatic");

        assertFalse("public int get() should NOT be recognized as a getter (no property name)", BeanUtil.isGetter(mGet));
        assertFalse("public String getValue(int) should NOT be recognized as a getter (has parameters)", BeanUtil.isGetter(mGetValue));
        assertFalse("public void getVoid() should NOT be recognized as a getter (void return)", BeanUtil.isGetter(mGetVoid));
        assertFalse("public boolean isReady(String) should NOT be recognized as a getter (has parameters)", BeanUtil.isGetter(mIsReady));
        assertFalse("public static String getStatic() should NOT be recognized as a getter (static method)", BeanUtil.isGetter(mGetStatic));
    }
}
