package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isAdder_1_SBTest {

    // Helper class containing a variety of method signatures
    static class Sample {
        public void addItem(String s) {}                     // valid adder
        public void addItem(String s, int i) {}              // too many parameters
        public int addItemReturn(String s) { return 0; }     // wrong return type
        public void setItem(String s) {}                     // wrong name
        private void addSecret(String s) {}                  // private but otherwise valid
    }

    @Test
    public void testIsAdder() throws Exception {
        // Obtain Method objects via reflection
        Method valid = Sample.class.getMethod("addItem", String.class);
        Method tooMany = Sample.class.getMethod("addItem", String.class, int.class);
        Method wrongReturn = Sample.class.getMethod("addItemReturn", String.class);
        Method wrongName = Sample.class.getMethod("setItem", String.class);
        Method privateMethod = Sample.class.getDeclaredMethod("addSecret", String.class);

        // Assertions covering the different branches of BeanUtil.isAdder
        assertTrue("Method with one parameter, void return, and name starting with 'add' should be recognized as an adder",
                BeanUtil.isAdder(valid));

        assertFalse("Method with more than one parameter should not be recognized as an adder",
                BeanUtil.isAdder(tooMany));

        assertFalse("Method with non‑void return type should not be recognized as an adder",
                BeanUtil.isAdder(wrongReturn));

        assertFalse("Method whose name does not start with the adder prefix should not be recognized as an adder",
                BeanUtil.isAdder(wrongName));

        assertTrue("Private method that otherwise matches the adder signature should be recognized as an adder",
                BeanUtil.isAdder(privateMethod));
    }
}
