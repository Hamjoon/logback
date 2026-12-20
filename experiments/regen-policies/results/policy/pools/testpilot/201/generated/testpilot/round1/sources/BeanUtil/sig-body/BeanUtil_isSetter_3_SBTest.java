package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanUtil#isSetter(java.lang.reflect.Method)}.
 */
public class BeanUtil_isSetter_3_SBTest {

    // Helper class containing various method signatures to be examined.
    private static class SampleBean {
        // valid setter
        public void setName(String name) {}

        // invalid: no parameters
        public void setNothing() {}

        // invalid: two parameters
        public void setTwo(String a, int b) {}

        // invalid: non‑void return type
        public String setAndReturn(String value) { return value; }

        // invalid: name does not start with "set"
        public void assignName(String name) {}
    }

    @Test
    public void testIsSetter() throws Exception {
        Method validSetter = SampleBean.class.getMethod("setName", String.class);
        Method noParam = SampleBean.class.getMethod("setNothing");
        Method twoParams = SampleBean.class.getMethod("setTwo", String.class, int.class);
        Method nonVoidReturn = SampleBean.class.getMethod("setAndReturn", String.class);
        Method wrongName = SampleBean.class.getMethod("assignName", String.class);

        // Positive case: should be recognised as a setter
        assertTrue("Method setName(String) should be identified as a setter",
                BeanUtil.isSetter(validSetter));

        // Negative cases: each should be rejected
        assertFalse("Method setNothing() has no parameters and should not be a setter",
                BeanUtil.isSetter(noParam));

        assertFalse("Method setTwo(String,int) has more than one parameter and should not be a setter",
                BeanUtil.isSetter(twoParams));

        assertFalse("Method setAndReturn(String) returns non‑void and should not be a setter",
                BeanUtil.isSetter(nonVoidReturn));

        assertFalse("Method assignName(String) does not start with 'set' and should not be a setter",
                BeanUtil.isSetter(wrongName));
    }
}
