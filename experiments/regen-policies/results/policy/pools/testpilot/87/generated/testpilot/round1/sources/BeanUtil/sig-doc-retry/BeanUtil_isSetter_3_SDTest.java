package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isSetter_3_SDTest {

    // Sample class containing a mix of setter‑like and non‑setter methods
    private static class Sample {
        public void setName(String name) {}                 // valid setter
        public void setAge(int age) {}                     // valid setter
        public void setURL(String url) {}                  // valid setter (capital letters)
        public void set(String s) {}                       // technically a setter according to BeanUtil implementation
        public void setName(String name, int extra) {}     // invalid – too many parameters
        public String getName() { return null; }           // invalid – wrong return type
        public void setName() {}                           // invalid – no parameters
    }

    @Test
    public void testIsSetter() throws Exception {
        Method mSetName = Sample.class.getMethod("setName", String.class);
        Method mSetAge = Sample.class.getMethod("setAge", int.class);
        Method mSetURL = Sample.class.getMethod("setURL", String.class);
        Method mSetShort = Sample.class.getMethod("set", String.class);
        Method mSetTwoParams = Sample.class.getMethod("setName", String.class, int.class);
        Method mGetName = Sample.class.getMethod("getName");
        Method mSetNoParam = Sample.class.getMethod("setName");

        // Positive cases – should be recognised as setters
        assertTrue("setName(String) should be a setter", BeanUtil.isSetter(mSetName));
        assertTrue("setAge(int) should be a setter", BeanUtil.isSetter(mSetAge));
        assertTrue("setURL(String) should be a setter", BeanUtil.isSetter(mSetURL));
        assertTrue("set(String) is recognised as a setter by BeanUtil", BeanUtil.isSetter(mSetShort));

        // Negative cases – should NOT be recognised as setters
        assertFalse("setName(String, int) has too many parameters", BeanUtil.isSetter(mSetTwoParams));
        assertFalse("getName() has wrong return type", BeanUtil.isSetter(mGetName));
        assertFalse("setName() has no parameters", BeanUtil.isSetter(mSetNoParam));
    }
}
