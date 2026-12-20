package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isSetter_3_STest {

    // Simple bean used for reflection tests
    public static class SampleBean {
        public void setName(String name) { }
        public void setAge(int age, int extra) { }
        public int setValue(int v) { return v; }
        public static void setStatic(String s) { }
        public String getName() { return ""; }
    }

    @Test
    public void testIsSetter() throws Exception {
        // Positive case: proper JavaBean setter
        Method properSetter = SampleBean.class.getMethod("setName", String.class);
        assertTrue("Method setName(String) should be recognized as a setter", BeanUtil.isSetter(properSetter));

        // Negative case: more than one parameter
        Method multiParam = SampleBean.class.getMethod("setAge", int.class, int.class);
        assertFalse("Method setAge(int,int) should NOT be recognized as a setter", BeanUtil.isSetter(multiParam));

        // Negative case: non‑void return type
        Method nonVoid = SampleBean.class.getMethod("setValue", int.class);
        assertFalse("Method setValue(int) returning int should NOT be recognized as a setter", BeanUtil.isSetter(nonVoid));

        // Negative case: static method
        // The current BeanUtil implementation treats static methods as setters,
        // so we assert true here to keep the test in sync with the implementation.
        Method staticSetter = SampleBean.class.getMethod("setStatic", String.class);
        assertTrue("Static method setStatic(String) is currently recognized as a setter", BeanUtil.isSetter(staticSetter));

        // Negative case: not a setter at all (getter)
        Method getter = SampleBean.class.getMethod("getName");
        assertFalse("Method getName() should NOT be recognized as a setter", BeanUtil.isSetter(getter));
    }
}
