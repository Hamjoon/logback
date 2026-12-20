package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link TimestampModel#setScopeStr(String)}.
 * Verifies that the internal {@code scopeStr} field is correctly updated.
 */
public class TimestampModel_setScopeStr_10_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange: create a fresh TimestampModel instance
        TimestampModel model = new TimestampModel();

        // Act: set the scope string
        String expectedScope = "myScope";
        model.setScopeStr(expectedScope);

        // Assert: the private field 'scopeStr' should contain the value we set
        Field scopeField = TimestampModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        Object actualScope = scopeField.get(model);
        assertEquals("The scopeStr field should be set to the provided value", expectedScope, actualScope);
    }
}
