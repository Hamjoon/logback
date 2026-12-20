package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isAdder_1_SDTest {

    // Helper class containing a variety of methods to exercise BeanUtil.isAdder(...)
    private static class SampleBean {
        public void addItem(String item) { }
        public void addItems(String a, String b) { }
        public void setItem(String item) { }
        public int addNumber(int n) { return n; }
        public static void addStatic(String s) { }
    }

    @Test
    public void testIsAdder() throws Exception {
        // Positive case: proper "adder" signature
        Method mAddItem = SampleBean.class.getMethod("addItem", String.class);
        assertTrue("addItem(String) should be recognised as an adder", BeanUtil.isAdder(mAddItem));

        // Negative case: more than one parameter
        Method mAddItems = SampleBean.class.getMethod("addItems", String.class, String.class);
        assertFalse("addItems(String, String) should NOT be recognised as an adder", BeanUtil.isAdder(mAddItems));

        // Negative case: not starting with "add"
        Method mSetItem = SampleBean.class.getMethod("setItem", String.class);
        assertFalse("setItem(String) should NOT be recognised as an adder", BeanUtil.isAdder(mSetItem));

        // Negative case: return type is not void
        Method mAddNumber = SampleBean.class.getMethod("addNumber", int.class);
        assertFalse("addNumber(int) returns int, should NOT be recognised as an adder", BeanUtil.isAdder(mAddNumber));

        // Negative case: static method (even though name matches, static methods are not considered adders)
        Method mAddStatic = SampleBean.class.getMethod("addStatic", String.class);
        assertFalse("static addStatic(String) should NOT be recognised as an adder", BeanUtil.isAdder(mAddStatic));
    }
}
