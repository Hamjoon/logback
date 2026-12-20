package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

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

        // Try to read the value via a public getter if it exists.
        try {
            Method getter = InsertFromJNDIModel.class.getMethod("getEnvEntryName");
            Object actual = getter.invoke(model);
            assertEquals("Getter should return the value set via setEnvEntryName",
                         expected, actual);
        } catch (NoSuchMethodException e) {
            // Fallback to reflection on the private field when no getter is present.
            Field f = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
            f.setAccessible(true);
            assertEquals("Reflectively accessed field should contain the value set via setEnvEntryName",
                         expected, f.get(model));
        }

        // ---- null value --------------------------------------------------------------
        model.setEnvEntryName(null);

        try {
            Method getter = InsertFromJNDIModel.class.getMethod("getEnvEntryName");
            Object actual = getter.invoke(model);
            assertNull("Getter should return null after setting null", actual);
        } catch (NoSuchMethodException e) {
            Field f = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
            f.setAccessible(true);
            assertNull("Reflectively accessed field should be null after setting null",
                       f.get(model));
        }
    }
}
