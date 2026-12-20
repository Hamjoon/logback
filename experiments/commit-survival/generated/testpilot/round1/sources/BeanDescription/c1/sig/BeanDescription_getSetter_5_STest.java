package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanDescription_getSetter_5_STest {

    // Simple bean used for the test
    public static class SampleBean {
        private String value;
        private int number;

        public void setValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public void setNumber(int number) {
            this.number = number;
        }

        public int getNumber() {
            return number;
        }
    }

    @Test
    public void testGetSetter() {
        BeanDescription bd = new BeanDescription(SampleBean.class);

        // Existing property "value"
        Method valueSetter = bd.getSetter("value");
        assertNotNull("Setter for property 'value' should not be null", valueSetter);
        assertEquals("setValue", valueSetter.getName());
        assertEquals(1, valueSetter.getParameterTypes().length);
        assertEquals(String.class, valueSetter.getParameterTypes()[0]);

        // Existing property "number"
        Method numberSetter = bd.getSetter("number");
        assertNotNull("Setter for property 'number' should not be null", numberSetter);
        assertEquals("setNumber", numberSetter.getName());
        assertEquals(1, numberSetter.getParameterTypes().length);
        assertEquals(int.class, numberSetter.getParameterTypes()[0]);

        // Non‑existent property should return null
        Method missingSetter = bd.getSetter("missing");
        assertNull("Setter for non‑existent property should be null", missingSetter);
    }
}
