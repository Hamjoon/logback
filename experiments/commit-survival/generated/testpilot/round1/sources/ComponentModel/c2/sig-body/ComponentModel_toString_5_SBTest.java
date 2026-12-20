package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ComponentModel_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a ComponentModel and set its internal state via reflection
        ComponentModel model = new ComponentModel();

        Field tagField = ComponentModel.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, "myTag");

        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(model, "my.package.MyClass");

        Field bodyTextField = ComponentModel.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        bodyTextField.set(model, "some body text");

        // Act: invoke toString()
        String actual = model.toString();

        // Assert: verify the string matches the expected format
        String expected = "ComponentModel [tag=myTag, className=my.package.MyClass, bodyText=some body text]";
        assertEquals("ComponentModel#toString() should return the formatted string", expected, actual);
    }
}
