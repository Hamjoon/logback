package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.List;
import static org.junit.Assert.*;

public class BeanUtil_isAdder_1_SDTest {

    // Helper class containing a variety of methods to exercise BeanUtil.isAdder(...)
    public static class TestBean {
        public void addItem(Object o) { }
        public void addItems(List<?> list) { }
        public void add() { }
        public void addItem(String s, int i) { }
        public void setItem(Object o) { }
        public String addNonVoid(Object o) { return ""; }
    }

    @Test
    public void testIsAdder() throws Exception {
        Class<?> clazz = TestBean.class;

        // Positive cases – should be recognised as adder methods
        Method mAddItem = clazz.getMethod("addItem", Object.class);
        assertTrue("addItem(Object) should be an adder", BeanUtil.isAdder(mAddItem));

        Method mAddItems = clazz.getMethod("addItems", List.class);
        assertTrue("addItems(List) should be an adder", BeanUtil.isAdder(mAddItems));

        // Negative cases – should NOT be recognised as adder methods
        Method mAddNoParam = clazz.getMethod("add");
        assertFalse("add() has no parameters and should not be an adder", BeanUtil.isAdder(mAddNoParam));

        Method mAddTwoParams = clazz.getMethod("addItem", String.class, int.class);
        assertFalse("addItem(String,int) has two parameters and should not be an adder", BeanUtil.isAdder(mAddTwoParams));

        Method mSetItem = clazz.getMethod("setItem", Object.class);
        assertFalse("setItem(Object) does not start with 'add' and should not be an adder", BeanUtil.isAdder(mSetItem));

        Method mAddNonVoid = clazz.getMethod("addNonVoid", Object.class);
        assertFalse("addNonVoid(Object) returns non‑void and should not be an adder", BeanUtil.isAdder(mAddNonVoid));
    }
}
