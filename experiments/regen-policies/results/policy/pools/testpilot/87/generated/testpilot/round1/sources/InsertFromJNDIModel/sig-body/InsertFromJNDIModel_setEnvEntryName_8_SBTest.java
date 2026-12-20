package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_setEnvEntryName_8_SBTest {

    @Test
    public void testSetEnvEntryName() throws Exception {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // First, set a non‑null value and verify it is stored correctly.
        String firstValue = "java:comp/env/jdbc/MyDS";
        model.setEnvEntryName(firstValue);

        Field field = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
        field.setAccessible(true);
        Object storedValue = field.get(model);
        assertEquals("The envEntryName field should contain the value set via setEnvEntryName",
                     firstValue, storedValue);

        // Next, set a null value and verify the field becomes null.
        model.setEnvEntryName(null);
        storedValue = field.get(model);
        assertNull("The envEntryName field should be null after setting null via setEnvEntryName",
                   storedValue);
    }
}
