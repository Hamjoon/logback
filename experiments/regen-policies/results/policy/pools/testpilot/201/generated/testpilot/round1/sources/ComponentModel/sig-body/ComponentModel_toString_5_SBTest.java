package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_toString_5_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a ComponentModel and set its fields
        ComponentModel model = new ComponentModel();
        // Assuming the ComponentModel class provides setters for these properties.
        // If the fields are public, they could be set directly; otherwise, use reflection as a fallback.
        try {
            model.getClass().getMethod("setTag", String.class).invoke(model, "myTag");
            model.getClass().getMethod("setClassName", String.class).invoke(model, "my.ClassName");
            model.getClass().getMethod("setBodyText", String.class).invoke(model, "some body text");
        } catch (Exception e) {
            // If setters are not present, set fields directly via reflection
            try {
                java.lang.reflect.Field tagField = ComponentModel.class.getDeclaredField("tag");
                java.lang.reflect.Field classNameField = ComponentModel.class.getDeclaredField("className");
                java.lang.reflect.Field bodyTextField = ComponentModel.class.getDeclaredField("bodyText");
                tagField.setAccessible(true);
                classNameField.setAccessible(true);
                bodyTextField.setAccessible(true);
                tagField.set(model, "myTag");
                classNameField.set(model, "my.ClassName");
                bodyTextField.set(model, "some body text");
            } catch (Exception ex) {
                fail("Unable to set up ComponentModel fields for the test: " + ex);
            }
        }

        // Act: invoke toString()
        String result = model.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "ComponentModel [tag=myTag, className=my.ClassName, bodyText=some body text]";
        assertEquals("ComponentModel.toString() did not produce the expected output", expected, result);
    }
}
