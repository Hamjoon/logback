package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isSetter_3_SBDTest {

    // Sample class containing various method signatures to test BeanUtil.isSetter
    private static class Sample {
        public void setValid(String value) {}                     // valid setter
        public void setNoParam() {}                               // no parameters
        public void setTwoParams(String a, int b) {}              // two parameters
        public String setWrongReturn(String value) { return value; } // non-void return
        public void notASetter(String value) {}                  // name does not start with "set"
    }

    @Test
    public void testIsSetter() throws Exception {
        // valid setter
        Method valid = Sample.class.getMethod("setValid", String.class);
        assertTrue("Expected setValid to be recognized as a setter", BeanUtil.isSetter(valid));

        // no parameters
        Method noParam = Sample.class.getMethod("setNoParam");
        assertFalse("Expected setNoParam to be rejected (no parameters)", BeanUtil.isSetter(noParam));

        // two parameters
        Method twoParams = Sample.class.getMethod("setTwoParams", String.class, int.class);
        assertFalse("Expected setTwoParams to be rejected (more than one parameter)", BeanUtil.isSetter(twoParams));

        // wrong return type
        Method wrongReturn = Sample.class.getMethod("setWrongReturn", String.class);
        assertFalse("Expected setWrongReturn to be rejected (return type not void)", BeanUtil.isSetter(wrongReturn));

        // method name does not start with "set"
        Method notASetter = Sample.class.getMethod("notASetter", String.class);
        assertFalse("Expected notASetter to be rejected (method name does not start with 'set')", BeanUtil.isSetter(notASetter));
    }
}
