package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isGetter_2_STest {

    // Helper class containing a variety of methods to be inspected.
    private static class Sample {
        public String getName() { return "name"; }
        public boolean isActive() { return true; }
        public void getVoid() {}
        public String getWithParam(String p) { return p; }
        public static String getStatic() { return "static"; }
        public String notGetter() { return "no"; }
        public boolean getBoolean() { return false; }
    }

    @Test
    public void testIsGetter() throws Exception {
        Method getName = Sample.class.getMethod("getName");
        Method isActive = Sample.class.getMethod("isActive");
        Method getVoid = Sample.class.getMethod("getVoid");
        Method getWithParam = Sample.class.getMethod("getWithParam", String.class);
        Method getStatic = Sample.class.getMethod("getStatic");
        Method notGetter = Sample.class.getMethod("notGetter");
        Method getBoolean = Sample.class.getMethod("getBoolean");

        // Positive cases
        assertTrue("public String getName() should be recognised as a getter", BeanUtil.isGetter(getName));
        assertTrue("public boolean isActive() should be recognised as a getter", BeanUtil.isGetter(isActive));
        assertTrue("public boolean getBoolean() should be recognised as a getter", BeanUtil.isGetter(getBoolean));

        // Negative cases
        assertFalse("public void getVoid() must NOT be a getter (void return)", BeanUtil.isGetter(getVoid));
        assertFalse("public String getWithParam(String) must NOT be a getter (has parameters)", BeanUtil.isGetter(getWithParam));
        assertFalse("public static String getStatic() must NOT be a getter (static method)", BeanUtil.isGetter(getStatic));
        assertFalse("public String notGetter() must NOT be a getter (wrong name)", BeanUtil.isGetter(notGetter));
    }
}
