package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#setAs(String)}.
 *
 * The {@code setAs} method is expected to store the supplied value in the
 * internal {@code as} field.  Because the model does not expose a public
 * accessor for this field, the test uses reflection to verify that the value
 * is correctly stored.
 */
public class InsertFromJNDIModel_setAs_6_STest {

    @Test
    public void testSetAs() throws Exception {
        // Arrange: create a fresh model instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Act: set the "as" attribute
        String expected = "myVariableName";
        model.setAs(expected);

        // Assert: the private field "as" now holds the expected value
        Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
        asField.setAccessible(true);
        Object actual = asField.get(model);
        assertEquals("The 'as' field should contain the value passed to setAs()", expected, actual);
    }
}
