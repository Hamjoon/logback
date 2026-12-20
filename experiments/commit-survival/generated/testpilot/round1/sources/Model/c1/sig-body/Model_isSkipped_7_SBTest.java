package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_isSkipped_7_SBTest {

    @Test
    public void testIsSkipped() throws Exception {
        // Arrange: create a Model instance and obtain access to its private 'skipped' field
        Model model = new Model();
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);

        // Act & Assert: when the field is true, isSkipped() must return true
        skippedField.setBoolean(model, true);
        assertTrue("isSkipped() should return true when the 'skipped' field is true",
                model.isSkipped());

        // Act & Assert: when the field is false, isSkipped() must return false
        skippedField.setBoolean(model, false);
        assertFalse("isSkipped() should return false when the 'skipped' field is false",
                model.isSkipped());
    }
}
