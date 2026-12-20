package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Model#setTag(String)}.
 */
public class Model_setTag_12_STest {

    @Test
    public void testSetTag() {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Act & Assert: set a non‑null tag and verify it is stored correctly
        String firstTag = "initialTag";
        model.setTag(firstTag);
        assertThat("Tag should be set to the value provided", model.getTag(),
                Matchers.is(firstTag));

        // Act & Assert: change the tag to another value
        String secondTag = "updatedTag";
        model.setTag(secondTag);
        assertThat("Tag should be updated to the new value", model.getTag(),
                Matchers.is(secondTag));

        // Act & Assert: set the tag to null and verify it is cleared
        model.setTag(null);
        assertNull("Tag should be null after setting a null value", model.getTag());
    }
}
