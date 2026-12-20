package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_SBDTest {

    // A simple bean with a variety of methods to exercise BeanUtil.isGetter
    private static class TestBean {
        public String getName() { return "test"; }
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }
        public void getVoid() {}
        public String getWithParam(String p) { return p; }
        public String fetchData() { return "data"; }
        public int isCount() { return 42; } // wrong return type for 'is' prefix
    }

    @Test
    public void testIsGetter() throws Exception {
        // Positive cases
        Method mGetName = TestBean.class.getMethod("getName");
        Method mIsActive = TestBean.class.getMethod("isActive");
        Method mIsEnabled = TestBean.class.getMethod("isEnabled");

        assertTrue("public String getName() should be recognised as a getter", BeanUtil.isGetter(mGetName));
        assertTrue("public boolean isActive() should be recognised as a getter", BeanUtil.isGetter(mIsActive));
        assertTrue("public Boolean isEnabled() should be recognised as a getter", BeanUtil.isGetter(mIsEnabled));

        // Negative cases
        Method mGetVoid = TestBean.class.getMethod("getVoid");
        Method mGetWithParam = TestBean.class.getMethod("getWithParam", String.class);
        Method mFetchData = TestBean.class.getMethod("fetchData");
        Method mIsCount = TestBean.class.getMethod("isCount");

        assertFalse("public void getVoid() must NOT be a getter (void return)", BeanUtil.isGetter(mGetVoid));
        assertFalse("public String getWithParam(String) must NOT be a getter (has parameters)", BeanUtil.isGetter(mGetWithParam));
        assertFalse("public String fetchData() must NOT be a getter (wrong prefix)", BeanUtil.isGetter(mFetchData));
        assertFalse("public int isCount() must NOT be a getter (is prefix with non‑boolean return)", BeanUtil.isGetter(mIsCount));
    }
}
