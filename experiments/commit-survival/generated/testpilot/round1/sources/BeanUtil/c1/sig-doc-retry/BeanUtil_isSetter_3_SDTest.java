package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isSetter_3_SDTest {

    // Simple bean used for reflection tests
    public static class TestBean {
        public void setName(String name) {}                 // valid setter
        public void setAge(int age) {}                     // valid setter
        public void setFlag(boolean flag) {}               // valid setter
        public void setInvalidReturn(String s) { }          // valid setter (but not used in tests)
        public String setInvalidReturnType(String s) { return s; } // invalid: returns String
        public static void setStatic(String s) {}          // static method – treated as a setter by BeanUtil
        public void setNoArgs() {}                         // invalid: no parameters
        public void setTwoArgs(String a, String b) {}      // invalid: two parameters
        public void getName() {}                           // not a setter
    }

    @Test
    public void testIsSetter() throws Exception {
        // Positive cases – should be recognized as setters
        Method setName = TestBean.class.getMethod("setName", String.class);
        Method setAge = TestBean.class.getMethod("setAge", int.class);
        Method setFlag = TestBean.class.getMethod("setFlag", boolean.class);
        assertTrue("setName should be a setter", BeanUtil.isSetter(setName));
        assertTrue("setAge should be a setter", BeanUtil.isSetter(setAge));
        assertTrue("setFlag should be a setter", BeanUtil.isSetter(setFlag));

        // Negative cases – should NOT be recognized as setters
        Method setInvalidReturnType = TestBean.class.getMethod("setInvalidReturnType", String.class);
        Method setStatic = TestBean.class.getMethod("setStatic", String.class);
        Method setNoArgs = TestBean.class.getMethod("setNoArgs");
        Method setTwoArgs = TestBean.class.getMethod("setTwoArgs", String.class, String.class);
        Method getName = TestBean.class.getMethod("getName");

        assertFalse("setInvalidReturnType returns non‑void, should not be a setter",
                BeanUtil.isSetter(setInvalidReturnType));
        // BeanUtil treats static methods as setters, so we expect true here
        assertTrue("static setter is considered a setter by BeanUtil", BeanUtil.isSetter(setStatic));
        assertFalse("setter with no arguments should not be considered a setter", BeanUtil.isSetter(setNoArgs));
        assertFalse("setter with two arguments should not be considered a setter", BeanUtil.isSetter(setTwoArgs));
        assertFalse("method not starting with set should not be considered a setter", BeanUtil.isSetter(getName));
    }
}
