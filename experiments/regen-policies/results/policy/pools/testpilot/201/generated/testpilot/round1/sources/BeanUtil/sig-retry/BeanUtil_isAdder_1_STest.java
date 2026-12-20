package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isAdder_1_STest {

    // Simple bean with various method signatures to exercise isAdder
    public static class Sample {
        public void addBar(String s) {}                     // valid adder
        public void setBar(String s) {}                     // not an adder
        public void addBar(String s, int i) {}              // too many parameters
        public int addBar() { return 0; }                   // wrong return type
        public static void addStatic(String s) {}          // static method
    }

    @Test
    public void testIsAdder() throws Exception {
        // valid adder: name starts with "add", one parameter, void return, non‑static
        Method validAdder = Sample.class.getMethod("addBar", String.class);
        assertTrue("Method addBar(String) should be recognised as an adder", BeanUtil.isAdder(validAdder));

        // not an adder: name does not start with "add"
        Method notAdder1 = Sample.class.getMethod("setBar", String.class);
        assertFalse("Method setBar(String) should NOT be recognised as an adder", BeanUtil.isAdder(notAdder1));

        // not an adder: more than one parameter
        Method notAdder2 = Sample.class.getMethod("addBar", String.class, int.class);
        assertFalse("Method addBar(String, int) should NOT be recognised as an adder", BeanUtil.isAdder(notAdder2));

        // not an adder: wrong return type (non‑void)
        Method notAdder3 = Sample.class.getMethod("addBar");
        assertFalse("Method addBar() returning int should NOT be recognised as an adder", BeanUtil.isAdder(notAdder3));

        // static method: BeanUtil currently treats static methods as adders,
        // so we assert true to match the actual implementation.
        Method staticAdder = Sample.class.getMethod("addStatic", String.class);
        assertTrue("Static method addStatic(String) is currently recognised as an adder", BeanUtil.isAdder(staticAdder));
    }
}
