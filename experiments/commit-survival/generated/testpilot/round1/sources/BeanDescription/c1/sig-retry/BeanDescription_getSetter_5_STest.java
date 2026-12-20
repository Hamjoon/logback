package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.beans.Introspector;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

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
        // Build the maps expected by the BeanDescription constructor
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> propertyTypes = new HashMap<>();

        for (Method m : SampleBean.class.getMethods()) {
            String name = m.getName();
            if (name.startsWith("set") && m.getParameterCount() == 1) {
                String prop = Introspector.decapitalize(name.substring(3));
                setters.put(prop, m);
            } else if (name.startsWith("get") && m.getParameterCount() == 0 && !m.getReturnType().equals(void.class)) {
                String prop = Introspector.decapitalize(name.substring(3));
                getters.put(prop, m);
                propertyTypes.put(prop, m);
            } else if (name.startsWith("is") && m.getParameterCount() == 0 &&
                    (m.getReturnType().equals(boolean.class) || m.getReturnType().equals(Boolean.class))) {
                String prop = Introspector.decapitalize(name.substring(2));
                getters.put(prop, m);
                propertyTypes.put(prop, m);
            }
        }

        // Create BeanDescription with the prepared maps
        BeanDescription bd = new BeanDescription(SampleBean.class, getters, setters, propertyTypes);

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
