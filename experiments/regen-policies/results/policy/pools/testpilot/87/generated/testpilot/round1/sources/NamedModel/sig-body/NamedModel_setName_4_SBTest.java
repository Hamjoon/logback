package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class NamedModel_setName_4_SBTest {

    @Test
    public void testSetName() throws Exception {
        NamedModel model = new NamedModel();

        // first set a regular name
        String firstName = "myLogger";
        model.setName(firstName);

        // verify via reflection that the private field was updated
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        assertEquals("The name field should contain the value set by setName()", firstName,
                (String) nameField.get(model));

        // now set a null name and verify the field becomes null
        model.setName(null);
        assertNull("The name field should be null after setting null", nameField.get(model));
    }
}
