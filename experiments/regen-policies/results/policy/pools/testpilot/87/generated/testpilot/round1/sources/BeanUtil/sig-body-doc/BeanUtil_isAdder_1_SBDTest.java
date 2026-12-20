package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isAdder_1_SBDTest {

    // Helper class containing various method signatures to be inspected.
    private static class SampleBean {
        public void addItem(String s) {}                     // valid adder
        public String addItemReturn(String s) { return s; } // invalid: non‑void return
        public void addItemNoParam() {}                     // invalid: no parameters
        public void setItem(String s) {}                     // invalid: wrong prefix
    }

    @Test
    public void testIsAdder() throws Exception {
        // Obtain Method objects via reflection.
        Method validAdder = SampleBean.class.getMethod("addItem", String.class);
        Method nonVoidReturn = SampleBean.class.getMethod("addItemReturn", String.class);
        Method noParam = SampleBean.class.getMethod("addItemNoParam");
        Method wrongPrefix = SampleBean.class.getMethod("setItem", String.class);

        // Verify BeanUtil.isAdder behaviour.
        assertTrue("Method with name 'add*', void return and one parameter should be recognised as an adder",
                BeanUtil.isAdder(validAdder));

        assertFalse("Method returning non‑void should not be recognised as an adder",
                BeanUtil.isAdder(nonVoidReturn));

        assertFalse("Method with zero parameters should not be recognised as an adder",
                BeanUtil.isAdder(noParam));

        assertFalse("Method whose name does not start with the adder prefix should not be recognised as an adder",
                BeanUtil.isAdder(wrongPrefix));
    }
}
