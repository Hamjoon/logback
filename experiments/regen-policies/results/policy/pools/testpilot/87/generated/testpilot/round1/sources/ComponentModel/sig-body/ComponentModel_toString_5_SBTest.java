package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link ComponentModel#toString()} implementation.
 */
public class ComponentModel_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create an anonymous concrete instance of the (possibly abstract) ComponentModel
        ComponentModel model = new ComponentModel() {};

        // Prepare test data
        String expectedTag = "myTag";
        String expectedClassName = "com.example.MyClass";
        String expectedBodyText = "some body text";

        // Use reflection to set the package‑private fields that toString() reads.
        // The fields are named exactly as used in the toString() implementation.
        Field tagField = ComponentModel.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, expectedTag);

        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(model, expectedClassName);

        Field bodyTextField = ComponentModel.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        bodyTextField.set(model, expectedBodyText);

        // Build the expected string according to the implementation contract.
        String expected = model.getClass().getSimpleName()
                + " [tag=" + expectedTag
                + ", className=" + expectedClassName
                + ", bodyText=" + expectedBodyText
                + "]";

        // Verify that toString() returns the expected representation.
        assertEquals(expected, model.toString());
    }
}
