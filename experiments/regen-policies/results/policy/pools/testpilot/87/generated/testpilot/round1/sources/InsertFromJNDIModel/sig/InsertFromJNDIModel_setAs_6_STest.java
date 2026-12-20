package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#setAs(String)}.
 */
public class InsertFromJNDIModel_setAs_6_STest {

    @Test
    public void testSetAs() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // ---- normal value -------------------------------------------------
        String expected = "myVariable";
        model.setAs(expected);

        // Verify the private field 'as' now holds the expected value.
        try {
            Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
            asField.setAccessible(true);
            Object actual = asField.get(model);
            assertEquals("The 'as' field should contain the value passed to setAs()", expected, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing the 'as' field: " + e);
        }

        // ---- null value ----------------------------------------------------
        model.setAs(null);
        try {
            Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
            asField.setAccessible(true);
            Object actual = asField.get(model);
            assertNull("The 'as' field should be null after setAs(null)", actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing the 'as' field after null assignment: " + e);
        }
    }
}
