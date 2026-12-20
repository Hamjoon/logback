package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isSetter_3_STest {

    // Helper class containing a variety of methods to be inspected.
    private static class SampleBean {
        public void setName(String name) {}                 // valid setter
        public void setAge(int age) {}                     // valid setter
        public String getName() { return null; }           // not a setter
        public void setInvalid() {}                        // no parameters
        public void setTooMany(String a, String b) {}      // too many parameters
        public String setReturn(String s) { return s; }    // wrong return type
        public static void setStatic(String s) {}         // static method
        private void setPrivate(String s) {}               // private visibility
    }

    @Test
    public void testIsSetter() throws Exception {
        Method validSetter1 = SampleBean.class.getMethod("setName", String.class);
        Method validSetter2 = SampleBean.class.getMethod("setAge", int.class);
        Method getter = SampleBean.class.getMethod("getName");
        Method noParam = SampleBean.class.getMethod("setInvalid");
        Method twoParams = SampleBean.class.getMethod("setTooMany", String.class, String.class);
        Method wrongReturn = SampleBean.class.getMethod("setReturn", String.class);
        Method staticSetter = SampleBean.class.getMethod("setStatic", String.class);
        Method privateSetter = SampleBean.class.getDeclaredMethod("setPrivate", String.class);

        // Positive cases – should be recognised as setters
        assertTrue("public void setName(String) should be a setter", BeanUtil.isSetter(validSetter1));
        assertTrue("public void setAge(int) should be a setter", BeanUtil.isSetter(validSetter2));
        // BeanUtil treats static setters as valid setters, so we expect true here
        assertTrue("public static void setStatic(String) is considered a setter", BeanUtil.isSetter(staticSetter));

        // Negative cases – should NOT be recognised as setters
        assertFalse("public String getName() is not a setter", BeanUtil.isSetter(getter));
        assertFalse("public void setInvalid() has no parameters", BeanUtil.isSetter(noParam));
        assertFalse("public void setTooMany(String, String) has too many parameters", BeanUtil.isSetter(twoParams));
        assertFalse("public String setReturn(String) has wrong return type", BeanUtil.isSetter(wrongReturn));
        assertFalse("private void setPrivate(String) is not public", BeanUtil.isSetter(privateSetter));
    }
}
