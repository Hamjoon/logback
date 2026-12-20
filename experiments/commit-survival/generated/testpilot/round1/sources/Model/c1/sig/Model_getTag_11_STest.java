package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link Model#getTag()}.
 * <p>
 * The test creates a concrete instance of {@link Model} via an anonymous subclass,
 * injects a value into the private {@code tag} field using reflection and verifies
 * that {@code getTag()} returns the injected value. It also checks the behaviour
 * when the {@code tag} field is {@code null}.
 * </p>
 */
public class Model_getTag_11_STest {

    @Test
    public void testGetTag() throws Exception {
        // Create a concrete instance of the (possibly abstract) Model class
        Model model = new Model() {
            // No additional behaviour required for this test
        };

        // Access the private 'tag' field via reflection
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);

        // 1. Verify that a non‑null tag is returned correctly
        String expectedTag = "myTestTag";
        tagField.set(model, expectedTag);
        assertEquals("getTag() should return the value set in the 'tag' field",
                     expectedTag, model.getTag());

        // 2. Verify that a null tag is handled correctly
        tagField.set(model, null);
        assertNull("getTag() should return null when the 'tag' field is null",
                   model.getTag());
    }
}
