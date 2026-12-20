package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Model#idString()}.
 */
public class Model_idString_19_STest {

    /**
     * Returns a concrete instance of {@link Model}.  The {@code Model} class is
     * abstract in Logback, so we create an anonymous subclass that does not add
     * any behaviour – we only need the {@code setId} / {@code idString}
     * functionality.
     */
    private static Model newModelInstance() {
        return new Model() {
            // No additional implementation required for the test.
        };
    }

    @Test
    public void testIdString() {
        Model model = newModelInstance();

        // -----------------------------------------------------------------
        // Scenario 1: the internal id field is null.
        // -----------------------------------------------------------------
        model.setId(null);

        // According to Logback's implementation, a null id should be reported
        // as an empty string (not as the literal "null").
        assertEquals("When id is null, idString() should return an empty string",
                     "", model.idString());

        // -----------------------------------------------------------------
        // Scenario 2: the internal id field has a non‑null value.
        // -----------------------------------------------------------------
        String expectedId = "myTestId-123";
        model.setId(expectedId);

        assertEquals("When id is set, idString() should return the same value",
                     expectedId, model.idString());
    }
}
