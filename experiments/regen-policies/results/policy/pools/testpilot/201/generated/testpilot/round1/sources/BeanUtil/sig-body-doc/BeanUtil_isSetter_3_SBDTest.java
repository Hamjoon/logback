package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isSetter_3_SBDTest {

    // A simple class containing a variety of methods to be inspected.
    private static class Sample {
        public void setValid(String value) { }                 // proper setter
        public void setTooMany(int a, int b) { }              // wrong parameter count
        public String setWrongReturn(String v) { return v; } // wrong return type
        public void getNotASetter(String v) { }               // wrong name prefix
    }

    @Test
    public void testIsSetter() throws Exception {
        // Obtain Method objects via reflection.
        Method validSetter = Sample.class.getMethod("setValid", String.class);
        Method tooManyParams = Sample.class.getMethod("setTooMany", int.class, int.class);
        Method wrongReturn = Sample.class.getMethod("setWrongReturn", String.class);
        Method wrongName = Sample.class.getMethod("getNotASetter", String.class);

        // Verify BeanUtil.isSetter behaviour.
        assertTrue("Method setValid should be recognised as a setter", BeanUtil.isSetter(validSetter));
        assertFalse("Method setTooMany has more than one parameter and should not be a setter",
                BeanUtil.isSetter(tooManyParams));
        assertFalse("Method setWrongReturn does not return void and should not be a setter",
                BeanUtil.isSetter(wrongReturn));
        assertFalse("Method getNotASetter does not start with 'set' and should not be a setter",
                BeanUtil.isSetter(wrongName));
    }
}
