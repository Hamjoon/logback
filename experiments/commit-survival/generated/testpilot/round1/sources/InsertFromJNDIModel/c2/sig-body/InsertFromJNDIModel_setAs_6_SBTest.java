package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_setAs_6_SBTest {

    @Test
    public void testSetAs() throws Exception {
        // Arrange
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Act – set a non‑null value
        String expected = "myAlias";
        model.setAs(expected);

        // Assert – verify the private field was updated
        Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
        asField.setAccessible(true);
        Object actual = asField.get(model);
        assertEquals("The 'as' field should contain the value passed to setAs()", expected, actual);

        // Act – set a null value
        model.setAs(null);

        // Assert – verify the field is now null
        Object actualAfterNull = asField.get(model);
        assertNull("The 'as' field should be null after calling setAs(null)", actualAfterNull);
    }
}
