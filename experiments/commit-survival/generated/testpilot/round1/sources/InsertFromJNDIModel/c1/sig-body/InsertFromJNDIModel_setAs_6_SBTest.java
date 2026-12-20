package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#setAs(String)}.
 * The test verifies that the private {@code as} field is correctly updated
 * for both a normal string value and {@code null}.
 */
public class InsertFromJNDIModel_setAs_6_SBTest {

    @Test
    public void testSetAs() throws Exception {
        // Arrange
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Act – set a non‑null value
        String firstValue = "myAlias";
        model.setAs(firstValue);

        // Assert – the private field should contain the value we set
        Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
        asField.setAccessible(true);
        Object storedValue = asField.get(model);
        assertEquals("The 'as' field should contain the value passed to setAs()", firstValue, storedValue);

        // Act – set a null value
        model.setAs(null);

        // Assert – the field should now be null
        storedValue = asField.get(model);
        assertNull("The 'as' field should be null after setAs(null)", storedValue);
    }
}
