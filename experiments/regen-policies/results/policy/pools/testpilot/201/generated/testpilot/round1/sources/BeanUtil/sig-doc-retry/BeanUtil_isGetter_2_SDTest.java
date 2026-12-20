package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_SDTest {

    // A simple bean used only for reflection in the test
    private static class SampleBean {
        public String getName() { return "test"; }
        public boolean isActive() { return true; }
        public int getCount(int delta) { return delta; }          // has a parameter → not a getter
        public void getVoid() {}                                 // returns void → not a getter
        public String fetchData() { return "data"; }             // wrong prefix → not a getter
        public Boolean is() { return Boolean.TRUE; }            // name is exactly "is" → still a valid getter per BeanUtil
    }

    @Test
    public void testIsGetter() throws Exception {
        // Positive cases
        Method mGetName = SampleBean.class.getMethod("getName");
        Method mIsActive = SampleBean.class.getMethod("isActive");
        Method mIs = SampleBean.class.getMethod("is");

        assertTrue("Method getName() should be recognised as a getter", BeanUtil.isGetter(mGetName));
        assertTrue("Method isActive() should be recognised as a getter", BeanUtil.isGetter(mIsActive));
        // BeanUtil treats a method named exactly "is" with a Boolean/boolean return type as a getter
        assertTrue("Method is() should be recognised as a getter (name is exactly \"is\")", BeanUtil.isGetter(mIs));

        // Negative cases
        Method mGetCount = SampleBean.class.getMethod("getCount", int.class);
        Method mGetVoid = SampleBean.class.getMethod("getVoid");
        Method mFetchData = SampleBean.class.getMethod("fetchData");

        assertFalse("Method getCount(int) has parameters and should NOT be a getter", BeanUtil.isGetter(mGetCount));
        assertFalse("Method getVoid() returns void and should NOT be a getter", BeanUtil.isGetter(mGetVoid));
        assertFalse("Method fetchData() does not follow getter naming convention", BeanUtil.isGetter(mFetchData));
    }
}
