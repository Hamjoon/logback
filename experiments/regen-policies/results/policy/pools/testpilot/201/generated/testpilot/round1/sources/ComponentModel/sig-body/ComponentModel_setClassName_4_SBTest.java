package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ComponentModel_setClassName_4_SBTest {

    @Test
    public void testSetClassName() throws Exception {
        ComponentModel model = new ComponentModel();

        // first, set a non‑null class name and verify the private field is updated
        String expected = "com.example.MyClass";
        model.setClassName(expected);

        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);
        assertEquals("The className field should contain the value passed to setClassName()", expected, actual);

        // second, set null and verify the field becomes null
        model.setClassName(null);
        Object afterNull = classNameField.get(model);
        assertNull("The className field should be null after setting a null value", afterNull);
    }
}
