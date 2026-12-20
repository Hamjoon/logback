package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link Model#setTag(String)}.
 * <p>
 * The test verifies that the private {@code tag} field of {@link Model}
 * is correctly updated when {@code setTag} is invoked.  Reflection is used
 * because {@code Model} does not expose a public accessor for the tag.
 */
public class Model_setTag_12_SBTest {

    @Test
    public void testSetTag() throws Exception {
        // Arrange
        Model model = new Model();
        String expectedTag = "myTestTag";

        // Act
        model.setTag(expectedTag);

        // Assert – use reflection to read the private 'tag' field
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        Object actualTag = tagField.get(model);

        assertEquals("The tag field should contain the value passed to setTag()", 
                     expectedTag, actualTag);
    }
}
