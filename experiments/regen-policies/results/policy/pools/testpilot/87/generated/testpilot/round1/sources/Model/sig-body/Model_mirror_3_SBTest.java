package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_mirror_3_SBTest {

    @Test
    public void testMirror() {
        // Create a source model and initialise its fields.
        Model src = new Model() {
            // no additional behaviour needed
        };
        src.tag = "sampleTag";
        src.bodyText = "sample body text";
        src.lineNumber = 123;

        // Create a destination model with different initial values.
        Model dest = new Model() {
            // no additional behaviour needed
        };
        dest.tag = "differentTag";
        dest.bodyText = "different body";
        dest.lineNumber = 0;

        // Perform the mirror operation.
        dest.mirror(src);

        // Verify that all fields have been copied correctly.
        assertEquals("Tag should be copied from source", src.tag, dest.tag);
        assertEquals("Body text should be copied from source", src.bodyText, dest.bodyText);
        assertEquals("Line number should be copied from source", src.lineNumber, dest.lineNumber);
    }
}
