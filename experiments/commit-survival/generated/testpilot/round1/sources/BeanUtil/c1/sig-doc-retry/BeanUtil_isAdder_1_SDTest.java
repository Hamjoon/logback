package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isAdder_1_SDTest {

    // Helper class containing a variety of method signatures
    private static class SampleBean {
        public void addItem(String item) { }                     // valid adder
        public void addItem(String item, int count) { }         // too many parameters
        public String addItemWrongReturn(String item) { return ""; } // wrong return type
        public void setItem(String item) { }                    // wrong name
        public void add() { }                                   // no parameters
    }

    @Test
    public void testIsAdder() throws Exception {
        Method validAdder = SampleBean.class.getMethod("addItem", String.class);
        Method tooManyParams = SampleBean.class.getMethod("addItem", String.class, int.class);
        Method wrongReturnMethod = SampleBean.class.getMethod("addItemWrongReturn", String.class);
        Method wrongName = SampleBean.class.getMethod("setItem", String.class);
        Method noParams = SampleBean.class.getMethod("add");

        // Positive case
        assertTrue("Method addItem(String) should be recognised as an adder",
                BeanUtil.isAdder(validAdder));

        // Negative cases
        assertFalse("Method addItem(String, int) has too many parameters",
                BeanUtil.isAdder(tooManyParams));

        assertFalse("Method addItemWrongReturn(String) returning String is not an adder",
                BeanUtil.isAdder(wrongReturnMethod));

        assertFalse("Method setItem(String) does not start with 'add'",
                BeanUtil.isAdder(wrongName));

        assertFalse("Method add() with no parameters is not an adder",
                BeanUtil.isAdder(noParams));
    }
}
