package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ComponentModel_setClassName_4_SBTest {

    @Test
    public void testSetClassName() throws Exception {
        ComponentModel model = new ComponentModel();

        // first assignment
        String firstClassName = "com.example.FirstClass";
        model.setClassName(firstClassName);

        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        Object storedValue = classNameField.get(model);
        assertEquals("The className field should contain the value set by setClassName()", 
                     firstClassName, storedValue);

        // second assignment (including null)
        model.setClassName(null);
        storedValue = classNameField.get(model);
        assertNull("The className field should be null after setting null", storedValue);
    }
}
