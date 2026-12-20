package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class InsertFromJNDIModel_getAs_5_SBTest {

    @Test
    public void testGetAs() throws Exception {
        // Create an instance of the model
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Use reflection to set the private 'as' field to a known value
        Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
        asField.setAccessible(true);
        asField.set(model, "expectedValue");

        // Verify that getAs() returns the value we set
        assertEquals("expectedValue", model.getAs());

        // Now set the field to null and verify that getAs() returns null
        asField.set(model, null);
        assertNull(model.getAs());
    }
}
