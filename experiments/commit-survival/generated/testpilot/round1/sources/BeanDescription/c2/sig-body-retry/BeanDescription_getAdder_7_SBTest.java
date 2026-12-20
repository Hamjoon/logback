package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanDescription_getAdder_7_SBTest {

    // Simple bean with an adder method following the Logback naming convention.
    public static class SampleBean {
        public void addFoo(String foo) { /* no‑op */ }
        public void setFoo(String foo) { /* no‑op */ }
        public String getFoo() { return null; }
    }

    @Test
    public void testGetAdder() {
        // Use the provided factory method that builds the BeanDescription
        // with the appropriate setter/getter/adder maps.
        BeanDescription bd = BeanDescription.getBeanDescription(SampleBean.class);

        // Existing adder
        Method adder = bd.getAdder("foo");
        assertNotNull("Adder for property 'foo' should be found", adder);
        assertEquals("addFoo", adder.getName());

        // Non‑existent adder
        assertNull("Adder for unknown property should be null", bd.getAdder("bar"));
    }
}
