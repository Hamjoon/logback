package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_toString_22_SBTest {

    /**
     * A simple concrete subclass of {@link Model} that allows us to set the
     * {@code tag} and {@code bodyText} fields directly. The fields in the real
     * {@code Model} class are {@code protected}, so we can assign them here.
     */
    private static class TestModel extends Model {
        TestModel(String tag, String bodyText) {
            this.tag = tag;
            this.bodyText = bodyText;
        }
    }

    @Test
    public void testToString() {
        // Arrange: create a model instance with known values
        String expectedTag = "myTag";
        String expectedBody = "some body text";
        TestModel model = new TestModel(expectedTag, expectedBody);

        // Act: invoke the method under test
        String actual = model.toString();

        // Build the expected string using the same logic as Model#toString()
        String expected = model.getClass().getSimpleName()
                + " [tag=" + expectedTag
                + ", bodyText=" + expectedBody
                + ", id=" + model.hashCode()
                + "]";

        // Assert: the actual string matches the expected format and content
        assertEquals("Model#toString() should produce the expected representation", expected, actual);
    }
}
