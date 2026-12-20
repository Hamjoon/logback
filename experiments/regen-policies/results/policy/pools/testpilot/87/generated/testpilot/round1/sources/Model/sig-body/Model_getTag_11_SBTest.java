package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#getTag()}.
 *
 * The {@code Model} class does not expose a public mutator for the {@code tag}
 * field, therefore this test uses reflection to set the private field and then
 * verifies that {@code getTag()} returns the expected value.
 */
public class Model_getTag_11_SBTest {

    @Test
    public void testGetTag() throws Exception {
        // Arrange: create a Model instance and set its private 'tag' field via reflection.
        Model model = new Model();

        // First scenario – a non‑null tag.
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        String expectedTag = "myTestTag";
        tagField.set(model, expectedTag);

        // Act & Assert: getTag should return the value we just set.
        assertEquals("The tag returned by getTag() should match the value set via reflection.",
                     expectedTag, model.getTag());

        // Second scenario – a null tag.
        tagField.set(model, null);
        assertNull("When the internal tag field is null, getTag() should return null.", model.getTag());
    }
}
