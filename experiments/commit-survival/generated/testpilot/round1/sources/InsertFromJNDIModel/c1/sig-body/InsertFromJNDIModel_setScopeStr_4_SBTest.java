package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#setScopeStr(String)}.
 * The test verifies that the supplied string is stored in the
 * {@code scopeStr} field of the model.
 */
public class InsertFromJNDIModel_setScopeStr_4_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange: create a fresh model instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Act: set the scope string
        String expected = "myScope";
        model.setScopeStr(expected);

        // Assert: the private field `scopeStr` now holds the expected value.
        Field scopeField = InsertFromJNDIModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        Object actual = scopeField.get(model);
        assertEquals("The scopeStr field should contain the value passed to setScopeStr()", expected, actual);
    }
}
