package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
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
        BeanDescription bd = new BeanDescription(SampleBean.class);

        // Existing adder
        Method adder = bd.getAdder("foo");
        assertNotNull("Adder for property 'foo' should be found", adder);
        assertEquals("addFoo", adder.getName());

        // Non‑existent adder
        assertNull("Adder for unknown property should be null", bd.getAdder("bar"));
    }
}
