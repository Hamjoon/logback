package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_setScopeStr_10_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange: create a fresh instance of TimestampModel
        TimestampModel model = new TimestampModel();

        // Act: set a non‑null scope string
        String expectedScope = "myScope";
        model.setScopeStr(expectedScope);

        // Use reflection to read the private field 'scopeStr'
        Field scopeField = TimestampModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        Object actualScope = scopeField.get(model);

        // Assert: the field should contain the value we set
        assertEquals("The scopeStr field should be set to the provided value", expectedScope, actualScope);

        // Act: set a null scope string
        model.setScopeStr(null);
        Object actualNullScope = scopeField.get(model);

        // Assert: the field should now be null
        assertNull("The scopeStr field should be null after setting null", actualNullScope);
    }
}
