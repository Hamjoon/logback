package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isAdder_1_STest {

    // Helper class containing a variety of methods to exercise BeanUtil.isAdder
    public static class TestBean {
        public void addItem(String s) {}                     // valid adder
        public void addItem(String s, int i) {}              // too many parameters
        public int addItemInt(String s) { return 0; }        // wrong return type
        public static void addItemStatic(String s) {}       // static method
        public void setItem(String s) {}                     // not an adder
        private void addSecret(String s) {}                 // non‑public (should be false)
    }

    @Test
    public void testIsAdder() throws Exception {
        // Positive case: public, non‑static, void, one parameter, name starts with "add"
        Method validAdder = TestBean.class.getMethod("addItem", String.class);
        assertTrue("public void addItem(String) should be recognised as an adder",
                BeanUtil.isAdder(validAdder));

        // Negative cases
        Method tooManyParams = TestBean.class.getMethod("addItem", String.class, int.class);
        assertFalse("Method with more than one parameter should not be an adder",
                BeanUtil.isAdder(tooManyParams));

        Method wrongReturnMethod = TestBean.class.getDeclaredMethod("addItemInt", String.class);
        assertFalse("Method returning non‑void should not be an adder",
                BeanUtil.isAdder(wrongReturnMethod));

        Method staticAdderMethod = TestBean.class.getDeclaredMethod("addItemStatic", String.class);
        assertFalse("Static method should not be an adder",
                BeanUtil.isAdder(staticAdderMethod));

        Method setter = TestBean.class.getMethod("setItem", String.class);
        assertFalse("Setter method should not be an adder",
                BeanUtil.isAdder(setter));

        Method privateAdder = TestBean.class.getDeclaredMethod("addSecret", String.class);
        privateAdder.setAccessible(true); // make it accessible for reflection
        assertFalse("Non‑public adder should not be recognised",
                BeanUtil.isAdder(privateAdder));
    }
}
