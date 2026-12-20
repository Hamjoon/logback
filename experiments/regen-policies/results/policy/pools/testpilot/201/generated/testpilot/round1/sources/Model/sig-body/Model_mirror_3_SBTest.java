package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_mirror_3_SBTest {

    @Test
    public void testMirror() {
        // Arrange: create source model and populate its fields
        Model source = new Model();
        source.tag = "sampleTag";
        source.bodyText = "sample body text";
        source.lineNumber = 123;

        // Arrange: create target model with different initial values
        Model target = new Model();
        target.tag = "initialTag";
        target.bodyText = "initial body";
        target.lineNumber = 0;

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: all fields should now match the source's fields
        assertEquals("Tag should be copied from source", source.tag, target.tag);
        assertEquals("Body text should be copied from source", source.bodyText, target.bodyText);
        assertEquals("Line number should be copied from source", source.lineNumber, target.lineNumber);

        // Additionally ensure the source remains unchanged
        assertEquals("Source tag should remain unchanged", "sampleTag", source.tag);
        assertEquals("Source body text should remain unchanged", "sample body text", source.bodyText);
        assertEquals("Source line number should remain unchanged", 123, source.lineNumber);
    }
}
