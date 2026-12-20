package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isAdder_1_SBDTest {

    // Simple helper class containing various method signatures
    private static class Dummy {
        public void addItem(String s) {}                     // valid adder
        public void addItem(String s, int i) {}             // too many parameters
        public int addItemInt(String s) { return 0; }       // wrong return type (still starts with "add")
        public void setItem(String s) {}                    // wrong name
    }

    @Test
    public void testIsAdder() throws Exception {
        // valid adder
        Method validAdder = Dummy.class.getMethod("addItem", String.class);
        assertTrue("Method with single parameter, void return, name starting with 'add' should be recognized as adder",
                BeanUtil.isAdder(validAdder));

        // too many parameters
        Method tooManyParams = Dummy.class.getMethod("addItem", String.class, int.class);
        assertFalse("Method with more than one parameter should not be recognized as adder",
                BeanUtil.isAdder(tooManyParams));

        // wrong return type
        Method intReturn = Dummy.class.getMethod("addItemInt", String.class);
        assertNotNull("Int-returning addItemInt method should be found", intReturn);
        assertFalse("Method returning non-void should not be recognized as adder",
                BeanUtil.isAdder(intReturn));

        // wrong name
        Method wrongName = Dummy.class.getMethod("setItem", String.class);
        assertFalse("Method not starting with 'add' should not be recognized as adder",
                BeanUtil.isAdder(wrongName));
    }
}
