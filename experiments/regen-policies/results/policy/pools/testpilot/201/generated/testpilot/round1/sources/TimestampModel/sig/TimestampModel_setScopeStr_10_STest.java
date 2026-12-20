package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setScopeStr(String)}.
 */
public class TimestampModel_setScopeStr_10_STest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange
        TimestampModel model = new TimestampModel();

        // Act – set a non‑null value
        String expectedScope = "relative";
        model.setScopeStr(expectedScope);

        // Assert – the private field 'scopeStr' should contain the value we set
        Field scopeField = TimestampModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        assertEquals("The scopeStr field should be set to the provided value",
                expectedScope, scopeField.get(model));

        // Act – set a null value
        model.setScopeStr(null);

        // Assert – the field should now be null
        assertNull("The scopeStr field should be null after setting null",
                scopeField.get(model));
    }
}
