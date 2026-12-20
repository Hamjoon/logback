package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_getAs_5_SBTest {

    @Test
    public void testGetAs() throws Exception {
        // Arrange: create the model and inject a known value into the private 'as' field
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
        asField.setAccessible(true);
        String expected = "sampleValue";
        asField.set(model, expected);

        // Act: retrieve the value via the public getter
        String actual = model.getAs();

        // Assert: the getter should return the exact value we injected
        assertEquals("getAs() should return the value stored in the 'as' field", expected, actual);
    }
}
