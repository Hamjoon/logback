package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_getAs_5_SBTest {

    @Test
    public void testGetAs() throws Exception {
        // Verify default state (no value set)
        InsertFromJNDIModel defaultModel = new InsertFromJNDIModel();
        assertNull("Default 'as' should be null", defaultModel.getAs());

        // Set the private 'as' field via reflection
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
        asField.setAccessible(true);
        String expected = "myJndiName";
        asField.set(model, expected);

        // Verify that getAs() returns the value we injected
        assertEquals("getAs() should return the value set in the 'as' field", expected, model.getAs());
    }
}
