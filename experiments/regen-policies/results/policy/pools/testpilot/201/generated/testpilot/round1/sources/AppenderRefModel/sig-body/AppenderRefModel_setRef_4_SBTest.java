package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_setRef_4_SBTest {

    @Test
    public void testSetRef() {
        AppenderRefModel model = new AppenderRefModel();

        // Verify that a normal string is stored correctly
        String refName = "myAppender";
        model.setRef(refName);
        try {
            java.lang.reflect.Field field = AppenderRefModel.class.getDeclaredField("ref");
            field.setAccessible(true);
            Object stored = field.get(model);
            assertEquals("The ref field should contain the value passed to setRef()", refName, stored);
        } catch (Exception e) {
            fail("Reflection on field 'ref' failed: " + e);
        }

        // Verify that setting a null reference results in a null field value
        model.setRef(null);
        try {
            java.lang.reflect.Field field = AppenderRefModel.class.getDeclaredField("ref");
            field.setAccessible(true);
            Object stored = field.get(model);
            assertNull("The ref field should be null after setRef(null)", stored);
        } catch (Exception e) {
            fail("Reflection on field 'ref' failed: " + e);
        }
    }
}
