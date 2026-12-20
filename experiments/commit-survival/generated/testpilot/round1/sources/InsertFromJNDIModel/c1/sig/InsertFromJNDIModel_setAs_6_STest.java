package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_setAs_6_STest {

    @Test
    public void testSetAs() throws Exception {
        // Arrange: create a fresh model instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Act: set a non‑null value
        model.setAs("myVariable");

        // Assert: the private field 'as' should now contain the supplied value
        Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
        asField.setAccessible(true);
        assertEquals("myVariable", asField.get(model));

        // Act: set a null value
        model.setAs(null);

        // Assert: the field should now be null
        assertNull(asField.get(model));
    }
}
