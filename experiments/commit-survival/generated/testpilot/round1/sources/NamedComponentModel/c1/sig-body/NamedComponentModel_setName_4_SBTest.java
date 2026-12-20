package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class NamedComponentModel_setName_4_SBTest {

    @Test
    public void testSetName() throws Exception {
        // Arrange
        NamedComponentModel model = new NamedComponentModel();

        // Act & Assert for a regular name
        String expected = "myComponent";
        model.setName(expected);

        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        Object actual = nameField.get(model);
        assertEquals("The name field should be set to the provided value", expected, actual);

        // Act & Assert for a null name
        model.setName(null);
        Object actualNull = nameField.get(model);
        assertNull("The name field should be null after setting null", actualNull);
    }
}
