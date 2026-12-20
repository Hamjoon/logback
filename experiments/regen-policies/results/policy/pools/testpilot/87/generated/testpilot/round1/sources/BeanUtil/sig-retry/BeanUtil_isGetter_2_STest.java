package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_STest {

    // Sample class containing a variety of methods to exercise BeanUtil.isGetter
    private static class Sample {
        public String getName() { return "test"; }               // valid getter
        public boolean isActive() { return true; }              // valid boolean getter
        public void getVoid() {}                                 // void return -> not a getter
        public String getWithParam(String p) { return p; }      // has parameter -> not a getter
        private String getPrivate() { return "private"; }       // non‑public -> still a getter according to BeanUtil logic
        public static String getStatic() { return "static"; }   // static -> not a getter
        public Boolean isReady() { return Boolean.TRUE; }       // valid Boolean getter (is‑prefix)
        public int isNumber() { return 42; }                    // invalid: is‑prefix but non‑boolean return
    }

    @Test
    public void testIsGetter() throws Exception {
        Method getName = Sample.class.getMethod("getName");
        Method isActive = Sample.class.getMethod("isActive");
        Method getVoid = Sample.class.getMethod("getVoid");
        Method getWithParam = Sample.class.getMethod("getWithParam", String.class);
        Method getPrivate = Sample.class.getDeclaredMethod("getPrivate");
        Method getStatic = Sample.class.getMethod("getStatic");
        Method isReady = Sample.class.getMethod("isReady");
        Method isNumber = Sample.class.getMethod("isNumber");

        // Positive cases
        assertTrue("public String getName() should be recognised as a getter", BeanUtil.isGetter(getName));
        assertTrue("public boolean isActive() should be recognised as a getter", BeanUtil.isGetter(isActive));
        assertTrue("public Boolean isReady() should be recognised as a getter", BeanUtil.isGetter(isReady));
        assertTrue("private String getPrivate() is recognised as a getter by BeanUtil logic", BeanUtil.isGetter(getPrivate));

        // Negative cases
        assertFalse("public void getVoid() must NOT be recognised as a getter", BeanUtil.isGetter(getVoid));
        assertFalse("public String getWithParam(String) must NOT be recognised as a getter", BeanUtil.isGetter(getWithParam));
        assertFalse("public static String getStatic() must NOT be recognised as a getter", BeanUtil.isGetter(getStatic));
        assertFalse("public int isNumber() must NOT be recognised as a getter (non‑boolean return)", BeanUtil.isGetter(isNumber));
    }
}
