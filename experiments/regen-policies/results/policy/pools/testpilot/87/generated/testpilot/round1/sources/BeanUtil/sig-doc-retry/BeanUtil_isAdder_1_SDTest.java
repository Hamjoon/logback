package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isAdder_1_SDTest {

    // Helper class containing a variety of methods to be inspected by BeanUtil.isAdder
    private static class SampleBean {
        // valid adder: name starts with "add", one parameter, returns void
        public void addItem(String item) {}

        // invalid: two parameters
        public void addItem(String item, int count) {}

        // invalid: returns non‑void
        public String addItemReturn(String item) { return item; }

        // invalid: does not start with "add"
        public void setItem(String item) {}

        // static method – BeanUtil.isAdder treats static methods as adders, so we expect true
        public static void addStatic(String item) {}
    }

    @Test
    public void testIsAdder() throws Exception {
        // Obtain Method objects for each candidate
        Method validAdder   = SampleBean.class.getMethod("addItem", String.class);
        Method twoParams    = SampleBean.class.getMethod("addItem", String.class, int.class);
        Method nonVoid      = SampleBean.class.getMethod("addItemReturn", String.class);
        Method notAdder     = SampleBean.class.getMethod("setItem", String.class);
        Method staticAdder  = SampleBean.class.getMethod("addStatic", String.class);

        // Positive case: should be recognised as an adder
        assertTrue("Method addItem(String) should be identified as an adder",
                BeanUtil.isAdder(validAdder));

        // Negative cases: each should NOT be recognised as an adder
        assertFalse("Method addItem(String, int) has more than one parameter",
                BeanUtil.isAdder(twoParams));

        assertFalse("Method addItemReturn(String) does not return void",
                BeanUtil.isAdder(nonVoid));

        assertFalse("Method setItem(String) does not start with 'add'",
                BeanUtil.isAdder(notAdder));

        // Static methods are currently considered adders by BeanUtil.isAdder,
        // so we assert true here to match the existing implementation.
        assertTrue("Static method addStatic(String) should be considered an adder",
                BeanUtil.isAdder(staticAdder));
    }
}
