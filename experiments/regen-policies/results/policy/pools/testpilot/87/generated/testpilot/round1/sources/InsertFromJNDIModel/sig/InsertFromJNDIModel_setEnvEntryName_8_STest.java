package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#setEnvEntryName(String)}.
 *
 * The test verifies that the supplied value is stored correctly and can be
 * retrieved via the corresponding getter (or, if the getter is absent, via
 * reflection on the private field). Both a normal string and {@code null}
 * are exercised in a single test method as required.
 */
public class InsertFromJNDIModel_setEnvEntryName_8_STest {

    @Test
    public void testSetEnvEntryName() throws Exception {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // ---- normal (non‑null) value -------------------------------------------------
        String expected = "java:comp/env/jdbc/MyDataSource";
        model.setEnvEntryName(expected);

        // Prefer the public getter if it exists.
        try {
            // If a getter is present we use it.
            assertEquals("Getter should return the value set via setEnvEntryName",
                         expected, model.getEnvEntryName());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback to reflection when no getter is available.
            Field f = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
            f.setAccessible(true);
            assertEquals("Reflectively accessed field should contain the value set via setEnvEntryName",
                         expected, f.get(model));
        }

        // ---- null value --------------------------------------------------------------
        model.setEnvEntryName(null);

        try {
            assertNull("Getter should return null after setting null",
                       model.getEnvEntryName());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            Field f = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
            f.setAccessible(true);
            assertNull("Reflectively accessed field should be null after setting null",
                       f.get(model));
        }
    }
}
