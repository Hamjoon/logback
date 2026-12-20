package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isAdder_1_SBTest {

    // Helper class containing various method signatures to be inspected.
    private static class Sample {
        // Valid adder: starts with "add", one parameter, void return.
        public void addItem(String item) {}

        // Invalid: wrong prefix.
        public void setItem(String item) {}

        // Invalid: more than one parameter.
        public void addItem(String item, int count) {}

        // Invalid: non‑void return type.
        public int addItemReturn(String item) { return 0; }

        // Invalid: correct name but static (still counts as a method, but BeanUtil only checks signature).
        public static void addStatic(String item) {}
    }

    @Test
    public void testIsAdder() throws Exception {
        // Positive case – should be recognised as an adder.
        Method validAdder = Sample.class.getMethod("addItem", String.class);
        assertTrue("Method addItem(String) should be identified as an adder", BeanUtil.isAdder(validAdder));

        // Negative cases.
        Method wrongPrefix = Sample.class.getMethod("setItem", String.class);
        assertFalse("Method setItem(String) does not start with the adder prefix", BeanUtil.isAdder(wrongPrefix));

        Method tooManyParams = Sample.class.getMethod("addItem", String.class, int.class);
        assertFalse("Method addItem(String, int) has more than one parameter", BeanUtil.isAdder(tooManyParams));

        Method nonVoidReturn = Sample.class.getMethod("addItemReturn", String.class);
        assertFalse("Method addItemReturn(String) does not return void", BeanUtil.isAdder(nonVoidReturn));

        Method staticAdder = Sample.class.getMethod("addStatic", String.class);
        // BeanUtil.isAdder does not explicitly reject static methods, but the signature still matches.
        // The test asserts the current expected behaviour (true) – adjust if implementation changes.
        assertTrue("Static method addStatic(String) matches adder signature", BeanUtil.isAdder(staticAdder));
    }
}
