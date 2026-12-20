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
        public String addItem(String item) { return ""; }       // wrong return type
        public void setItem(String item) { }                    // wrong name
        public void add() { }                                   // no parameters
    }

    @Test
    public void testIsAdder() throws Exception {
        Method validAdder = SampleBean.class.getMethod("addItem", String.class);
        Method tooManyParams = SampleBean.class.getMethod("addItem", String.class, int.class);
        Method wrongReturn = SampleBean.class.getMethod("addItem", String.class);
        // The method with wrong return type is overloaded; we need to fetch the specific one.
        // Since both have same name and parameter types, we retrieve it via getDeclaredMethods.
        Method wrongReturnMethod = null;
        for (Method m : SampleBean.class.getDeclaredMethods()) {
            if (m.getName().equals("addItem") && m.getReturnType() == String.class) {
                wrongReturnMethod = m;
                break;
            }
        }
        Method wrongName = SampleBean.class.getMethod("setItem", String.class);
        Method noParams = SampleBean.class.getMethod("add");

        // Positive case
        assertTrue("Method addItem(String) should be recognised as an adder",
                BeanUtil.isAdder(validAdder));

        // Negative cases
        assertFalse("Method addItem(String, int) has too many parameters",
                BeanUtil.isAdder(tooManyParams));

        assertFalse("Method addItem(String) returning String is not an adder",
                BeanUtil.isAdder(wrongReturnMethod));

        assertFalse("Method setItem(String) does not start with 'add'",
                BeanUtil.isAdder(wrongName));

        assertFalse("Method add() with no parameters is not an adder",
                BeanUtil.isAdder(noParams));
    }
}
