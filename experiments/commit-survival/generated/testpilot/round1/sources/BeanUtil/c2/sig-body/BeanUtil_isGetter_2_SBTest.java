package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_SBTest {

    // Sample class containing a variety of methods to be inspected by BeanUtil.isGetter
    private static class Sample {
        public String getName() { return "test"; }
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }
        public void getVoid() {}
        public String getWithParam(String p) { return p; }
        public String fetchData() { return "data"; }
        public String isString() { return "not boolean"; }
        public int getNumber() { return 42; }
    }

    @Test
    public void testIsGetter() throws Exception {
        // Positive cases – should be recognised as getters
        Method mGetName = Sample.class.getMethod("getName");
        assertTrue("public String getName() should be a getter", BeanUtil.isGetter(mGetName));

        Method mIsActive = Sample.class.getMethod("isActive");
        assertTrue("public boolean isActive() should be a getter", BeanUtil.isGetter(mIsActive));

        Method mIsEnabled = Sample.class.getMethod("isEnabled");
        assertTrue("public Boolean isEnabled() should be a getter", BeanUtil.isGetter(mIsEnabled));

        Method mGetNumber = Sample.class.getMethod("getNumber");
        assertTrue("public int getNumber() should be a getter", BeanUtil.isGetter(mGetNumber));

        // Negative cases – should NOT be recognised as getters
        Method mGetVoid = Sample.class.getMethod("getVoid");
        assertFalse("public void getVoid() should NOT be a getter (void return)", BeanUtil.isGetter(mGetVoid));

        Method mGetWithParam = Sample.class.getMethod("getWithParam", String.class);
        assertFalse("public String getWithParam(String) should NOT be a getter (has parameters)", BeanUtil.isGetter(mGetWithParam));

        Method mFetchData = Sample.class.getMethod("fetchData");
        assertFalse("public String fetchData() should NOT be a getter (wrong prefix)", BeanUtil.isGetter(mFetchData));

        Method mIsString = Sample.class.getMethod("isString");
        assertFalse("public String isString() should NOT be a getter (is‑prefix but non‑boolean return)", BeanUtil.isGetter(mIsString));
    }
}
