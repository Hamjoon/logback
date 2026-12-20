package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#setAs(String)}.
 *
 * The test verifies that the {@code as} property of the model is correctly
 * updated when {@code setAs} is invoked.  Because the class does not expose a
 * public getter for the property, the test uses reflection to read the
 * underlying field.
 */
public class InsertFromJNDIModel_setAs_6_STest {

    @Test
    public void testSetAs() throws Exception {
        // Arrange: create a fresh model instance.
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Act: set the "as" attribute to a non‑null value.
        String expected = "myVariableName";
        model.setAs(expected);

        // Assert: the private field "as" now holds the expected value.
        Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
        asField.setAccessible(true);
        Object actual = asField.get(model);
        assertEquals("The 'as' field should contain the value passed to setAs()", expected, actual);

        // Act: set the "as" attribute to null.
        model.setAs(null);

        // Assert: the field should now be null.
        actual = asField.get(model);
        assertNull("The 'as' field should be null after setAs(null)", actual);
    }
}
