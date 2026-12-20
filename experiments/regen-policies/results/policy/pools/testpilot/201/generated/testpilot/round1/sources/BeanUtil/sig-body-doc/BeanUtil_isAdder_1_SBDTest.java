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
        public int addItem(String s) { return 0; }          // wrong return type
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
        Method wrongReturn = Dummy.class.getMethod("addItem", String.class);
        // we need a distinct method with same name but different return type; use reflection on declared methods
        // to fetch the one returning int
        Method intReturn = null;
        for (Method m : Dummy.class.getDeclaredMethods()) {
            if (m.getName().equals("addItem") && m.getReturnType() == int.class) {
                intReturn = m;
                break;
            }
        }
        assertNotNull("Int-returning addItem method should be found", intReturn);
        assertFalse("Method returning non-void should not be recognized as adder",
                BeanUtil.isAdder(intReturn));

        // wrong name
        Method wrongName = Dummy.class.getMethod("setItem", String.class);
        assertFalse("Method not starting with 'add' should not be recognized as adder",
                BeanUtil.isAdder(wrongName));
    }
}
