package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_idString_19_STest {

    @Test
    public void testIdString() throws Exception {
        // Create a Model instance (assumes a public no‑arg constructor)
        Model model = new Model();

        // ---- Scenario 1: id is a non‑null Long ----
        Field idField = Model.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(model, Long.valueOf(123L));

        String result = model.idString();
        assertEquals("123", result);

        // ---- Scenario 2: id is null ----
        idField.set(model, null);
        String nullResult = model.idString();
        assertEquals("null", nullResult);
    }
}
