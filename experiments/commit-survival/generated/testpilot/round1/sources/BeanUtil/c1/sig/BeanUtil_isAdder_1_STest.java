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
        public int addItem(String s) { return 0; }           // wrong return type
        public static void addItem(String s) {}             // static method
        public void setItem(String s) {}                     // not an adder
        private void addSecret(String s) {}                 // non‑public (should be false)
    }

    @Test
    public void testIsAdder() throws Exception {
        Method validAdder = TestBean.class.getMethod("addItem", String.class);
        Method tooManyParams = TestBean.class.getMethod("addItem", String.class, int.class);
        Method wrongReturn = TestBean.class.getMethod("addItem", String.class);
        // The method with wrong return type is overloaded; fetch the one returning int
        Method wrongReturnMethod = TestBean.class.getDeclaredMethod("addItem", String.class);
        // Ensure we get the int‑returning version (reflection prefers the first declared)
        // Since both have same name and parameters, we need to differentiate via return type:
        // Use getDeclaredMethods and filter.
        for (Method m : TestBean.class.getDeclaredMethods()) {
            if (m.getName().equals("addItem") && m.getReturnType() == int.class) {
                wrongReturnMethod = m;
                break;
            }
        }
        Method staticAdder = TestBean.class.getMethod("addItem", String.class);
        // The static version is also named addItem; retrieve it via getDeclaredMethod and check modifiers
        Method staticAdderMethod = null;
        for (Method m : TestBean.class.getDeclaredMethods()) {
            if (m.getName().equals("addItem") && java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                staticAdderMethod = m;
                break;
            }
        }
        Method setter = TestBean.class.getMethod("setItem", String.class);
        Method privateAdder = TestBean.class.getDeclaredMethod("addSecret", String.class);
        privateAdder.setAccessible(true); // make it accessible for reflection

        // Positive case: public, non‑static, void, one parameter, name starts with "add"
        assertTrue("public void addItem(String) should be recognised as an adder",
                BeanUtil.isAdder(validAdder));

        // Negative cases
        assertFalse("Method with more than one parameter should not be an adder",
                BeanUtil.isAdder(tooManyParams));

        assertFalse("Method returning non‑void should not be an adder",
                BeanUtil.isAdder(wrongReturnMethod));

        assertFalse("Static method should not be an adder",
                BeanUtil.isAdder(staticAdderMethod));

        assertFalse("Setter method should not be an adder",
                BeanUtil.isAdder(setter));

        assertFalse("Non‑public adder should not be recognised",
                BeanUtil.isAdder(privateAdder));
    }
}
