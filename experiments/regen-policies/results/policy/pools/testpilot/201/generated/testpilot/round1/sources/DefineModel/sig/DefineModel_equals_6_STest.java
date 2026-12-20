package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefineModel_equals_6_STest {

    @Test
    public void testEquals() throws Exception {
        // create two instances with identical state
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        // use reflection to set the (presumed) private fields 'name' and 'value'
        Field nameField = DefineModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        Field valueField = DefineModel.class.getDeclaredField("value");
        valueField.setAccessible(true);

        nameField.set(dm1, "myName");
        valueField.set(dm1, "myValue");
        nameField.set(dm2, "myName");
        valueField.set(dm2, "myValue");

        // objects with same content should be equal
        assertTrue("Objects with identical fields must be equal", dm1.equals(dm2));
        assertTrue("Equality must be symmetric", dm2.equals(dm1));

        // equality must be false when compared with null
        assertFalse("Object must not be equal to null", dm1.equals(null));

        // equality must be false when compared with an unrelated type
        assertFalse("Object must not be equal to an instance of another class", dm1.equals("some string"));

        // change one field and verify inequality
        nameField.set(dm2, "differentName");
        assertFalse("Objects with different 'name' should not be equal", dm1.equals(dm2));

        // restore name, change value and verify inequality
        nameField.set(dm2, "myName");
        valueField.set(dm2, "differentValue");
        assertFalse("Objects with different 'value' should not be equal", dm1.equals(dm2));
    }
}
