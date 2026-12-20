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
        Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
        asField.setAccessible(true);

        // Act & Assert – set a non‑null value
        String expected = "myAsValue";
        model.setAs(expected);
        Object actual = asField.get(model);
        assertEquals("The 'as' field should contain the value passed to setAs()", expected, actual);

        // Act & Assert – set a null value
        model.setAs(null);
        assertNull("The 'as' field should be null after setting null", asField.get(model));
    }
}
