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
        String expected = "java:comp/env/jdbc/MyDataSource";
        model.setEnvEntryName(expected);

        Field field = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
        field.setAccessible(true);
        Object actual = field.get(model);
        assertEquals("The envEntryName field should contain the value passed to setEnvEntryName",
                     expected, actual);

        // Next, set a null value and verify the field becomes null.
        model.setEnvEntryName(null);
        Object actualNull = field.get(model);
        assertNull("The envEntryName field should be null after setting null", actualNull);
    }
}
