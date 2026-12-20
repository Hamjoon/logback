package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_setRef_4_SBTest {

    @Test
    public void testSetRef() {
        AppenderRefModel model = new AppenderRefModel();

        // first, set a non‑null reference and verify the private field
        String expectedRef = "myAppender";
        model.setRef(expectedRef);
        try {
            java.lang.reflect.Field refField = AppenderRefModel.class.getDeclaredField("ref");
            refField.setAccessible(true);
            Object actualRef = refField.get(model);
            assertEquals("The ref field should contain the value passed to setRef()", expectedRef, actualRef);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'ref' field via reflection: " + e);
        }

        // second, set a null reference and verify the field becomes null
        model.setRef(null);
        try {
            java.lang.reflect.Field refField = AppenderRefModel.class.getDeclaredField("ref");
            refField.setAccessible(true);
            Object actualRef = refField.get(model);
            assertNull("The ref field should be null after setting null", actualRef);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'ref' field via reflection: " + e);
        }
    }
}
