package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class BeanUtil_isSetter_3_SBTest {

    // Helper class containing a variety of method signatures
    private static class Sample {
        public void setValid(String value) { }
        public void setNoParam() { }
        public int setWrongReturn(String value) { return 0; }
        public void getNotASetter() { }
        public void setTwoParams(String a, int b) { }
    }

    @Test
    public void testIsSetter() throws Exception {
        // Positive case: correct setter signature
        Method validSetter = Sample.class.getMethod("setValid", String.class);
        assertTrue("Method setValid should be recognized as a setter", BeanUtil.isSetter(validSetter));

        // Negative case: no parameters
        Method noParam = Sample.class.getMethod("setNoParam");
        assertFalse("Method setNoParam has no parameters and should not be a setter", BeanUtil.isSetter(noParam));

        // Negative case: wrong return type
        Method wrongReturn = Sample.class.getMethod("setWrongReturn", String.class);
        assertFalse("Method setWrongReturn returns int and should not be a setter", BeanUtil.isSetter(wrongReturn));

        // Negative case: name does not start with 'set'
        Method notASetter = Sample.class.getMethod("getNotASetter");
        assertFalse("Method getNotASetter does not start with 'set' and should not be a setter", BeanUtil.isSetter(notASetter));

        // Negative case: more than one parameter
        Method twoParams = Sample.class.getMethod("setTwoParams", String.class, int.class);
        assertFalse("Method setTwoParams has two parameters and should not be a setter", BeanUtil.isSetter(twoParams));
    }
}
