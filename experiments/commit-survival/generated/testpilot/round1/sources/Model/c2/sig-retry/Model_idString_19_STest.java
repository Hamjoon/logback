package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Model#idString()}.
 *
 * The original test tried to set a non‑existent {@code Long} field named {@code id}.
 * In the actual {@code Model} implementation the {@code id} field is a {@code String},
 * therefore the test now sets a {@code String} value via reflection and verifies the
 * behaviour of {@code idString()} for both non‑null and null cases.
 */
public class Model_idString_19_STest {

    @Test
    public void testIdString() throws Exception {
        // Create a Model instance (assumes a public no‑arg constructor)
        Model model = new Model();

        // ---- Scenario 1: id is a non‑null String ----
        Field idField = Model.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(model, "123");

        String result = model.idString();
        assertEquals("123", result);

        // ---- Scenario 2: id is null ----
        idField.set(model, null);
        String nullResult = model.idString();
        assertEquals("null", nullResult);
    }
}
