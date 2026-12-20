package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isSetter_3_SBDTest {

    // Helper class containing a variety of methods to be inspected.
    private static class Sample {
        public void setValid(String s) { }
        public void setNoParams() { }
        public void setTwoParams(String s, int i) { }
        public int setReturnsInt(String s) { return 0; }
        public String getSomething() { return ""; }
        public void notASetter(String s) { }
    }

    @Test
    public void testIsSetter() throws Exception {
        // Positive case – proper JavaBeans setter
        Method mValid = Sample.class.getMethod("setValid", String.class);
        assertTrue("setValid should be recognised as a setter", BeanUtil.isSetter(mValid));

        // Negative case – wrong name (does not start with "set")
        Method mNotASetter = Sample.class.getMethod("notASetter", String.class);
        assertFalse("notASetter should NOT be recognised as a setter (wrong prefix)", BeanUtil.isSetter(mNotASetter));

        // Negative case – no parameters
        Method mNoParams = Sample.class.getMethod("setNoParams");
        assertFalse("setNoParams should NOT be recognised as a setter (no parameters)", BeanUtil.isSetter(mNoParams));

        // Negative case – more than one parameter
        Method mTwoParams = Sample.class.getMethod("setTwoParams", String.class, int.class);
        assertFalse("setTwoParams should NOT be recognised as a setter (multiple parameters)", BeanUtil.isSetter(mTwoParams));

        // Negative case – return type is not void
        Method mReturnsInt = Sample.class.getMethod("setReturnsInt", String.class);
        assertFalse("setReturnsInt should NOT be recognised as a setter (non‑void return type)", BeanUtil.isSetter(mReturnsInt));

        // Negative case – method is a getter, not a setter
        Method mGetter = Sample.class.getMethod("getSomething");
        assertFalse("getSomething should NOT be recognised as a setter (getter)", BeanUtil.isSetter(mGetter));
    }
}
