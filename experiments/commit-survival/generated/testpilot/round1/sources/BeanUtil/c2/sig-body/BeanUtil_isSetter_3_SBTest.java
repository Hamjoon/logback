package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isSetter_3_SBTest {

    // Helper class containing a variety of method signatures
    private static class Sample {
        public void setValid(String value) { }
        public int setWrongReturn(String value) { return 0; }
        public void setNoParam() { }
        public void setTwoParams(String a, int b) { }
        public void getNotASetter(String value) { }
    }

    @Test
    public void testIsSetter() throws Exception {
        // Valid setter: void return, one parameter, name starts with "set"
        Method valid = Sample.class.getMethod("setValid", String.class);
        assertTrue("Expected setValid to be recognized as a setter", BeanUtil.isSetter(valid));

        // Wrong return type (int instead of void)
        Method wrongReturn = Sample.class.getMethod("setWrongReturn", String.class);
        assertFalse("Expected setWrongReturn to be rejected due to non‑void return type",
                BeanUtil.isSetter(wrongReturn));

        // No parameters
        Method noParam = Sample.class.getMethod("setNoParam");
        assertFalse("Expected setNoParam to be rejected due to missing parameter",
                BeanUtil.isSetter(noParam));

        // Two parameters
        Method twoParams = Sample.class.getMethod("setTwoParams", String.class, int.class);
        assertFalse("Expected setTwoParams to be rejected due to extra parameters",
                BeanUtil.isSetter(twoParams));

        // Method name does not start with "set"
        Method notASetter = Sample.class.getMethod("getNotASetter", String.class);
        assertFalse("Expected getNotASetter to be rejected because it does not start with 'set'",
                BeanUtil.isSetter(notASetter));
    }
}
