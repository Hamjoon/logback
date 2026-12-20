package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isSetter_3_SBDTest {

    // A simple class containing methods that will be inspected by the test.
    private static class Sample {
        public void setValid(String value) {}               // proper setter
        public void setNoParam() {}                         // missing parameter
        public void setTwoParams(String a, String b) {}    // too many parameters
        public String setWrongReturn(String value) { return value; } // non‑void return
        public void getSomething() {}                       // not a setter name
    }

    @Test
    public void testIsSetter() throws Exception {
        Method validSetter = Sample.class.getMethod("setValid", String.class);
        Method noParam = Sample.class.getMethod("setNoParam");
        Method twoParams = Sample.class.getMethod("setTwoParams", String.class, String.class);
        Method wrongReturn = Sample.class.getMethod("setWrongReturn", String.class);
        Method notASetter = Sample.class.getMethod("getSomething");

        // Positive case: a standard JavaBeans setter
        assertTrue("setValid should be recognised as a setter", BeanUtil.isSetter(validSetter));

        // Negative cases
        assertFalse("setNoParam should NOT be recognised as a setter (no parameters)", BeanUtil.isSetter(noParam));
        assertFalse("setTwoParams should NOT be recognised as a setter (more than one parameter)", BeanUtil.isSetter(twoParams));
        assertFalse("setWrongReturn should NOT be recognised as a setter (non‑void return type)", BeanUtil.isSetter(wrongReturn));
        assertFalse("getSomething should NOT be recognised as a setter (wrong name prefix)", BeanUtil.isSetter(notASetter));
    }
}
