package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isAdder_1_SBTest {

    // Helper class containing a variety of methods to be inspected by BeanUtil.isAdder
    private static class SampleBean {
        public void addItem(String item) {}                     // valid adder
        public void addItem(String item, int count) {}         // too many parameters
        public void addItem() {}                               // no parameters
        public int addItemInt(String item) { return 0; }       // wrong return type (still starts with "add")
        public void setItem(String item) {}                    // wrong prefix
        public void addItem(Object obj) {}                     // valid adder (different param type)
    }

    @Test
    public void testIsAdder() throws Exception {
        Method validAdder = SampleBean.class.getMethod("addItem", String.class);
        Method tooManyParams = SampleBean.class.getMethod("addItem", String.class, int.class);
        Method noParams = SampleBean.class.getMethod("addItem");
        Method wrongReturnMethod = SampleBean.class.getMethod("addItemInt", String.class);
        Method wrongPrefix = SampleBean.class.getMethod("setItem", String.class);
        Method validAdderObject = SampleBean.class.getMethod("addItem", Object.class);

        // Assertions
        assertTrue("Method with one parameter, void return, and 'add' prefix should be recognized as adder",
                BeanUtil.isAdder(validAdder));

        assertFalse("Method with more than one parameter should not be recognized as adder",
                BeanUtil.isAdder(tooManyParams));

        assertFalse("Method with no parameters should not be recognized as adder",
                BeanUtil.isAdder(noParams));

        assertFalse("Method with non‑void return type should not be recognized as adder",
                BeanUtil.isAdder(wrongReturnMethod));

        assertFalse("Method whose name does not start with the adder prefix should not be recognized as adder",
                BeanUtil.isAdder(wrongPrefix));

        assertTrue("Method with one parameter of any type, void return, and 'add' prefix should be recognized as adder",
                BeanUtil.isAdder(validAdderObject));
    }
}
