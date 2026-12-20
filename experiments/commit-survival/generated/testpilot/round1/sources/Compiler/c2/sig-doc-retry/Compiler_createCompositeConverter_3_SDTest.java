package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link Compiler#createCompositeConverter(ch.qos.logback.core.pattern.parser.CompositeNode)}.
 */
public class Compiler_createCompositeConverter_3_SDTest {

    @Test
    public void testCreateCompositeConverter() {
        // Arrange: create a Compiler instance (raw type is sufficient for the test)
        Compiler compiler = new Compiler();

        // Build a CompositeNode that represents a "replace" composite converter.
        // The constructor arguments are: name, options, children.
        CompositeNode node = new CompositeNode(
                "replace",
                Arrays.asList("foo", "bar"),
                Collections.emptyList()
        );

        // Act: invoke the method under test
        CompositeConverter<Object> result = compiler.createCompositeConverter(node);

        // Assert: a non‑null converter of the expected concrete type is returned
        assertNotNull("The created converter should not be null", result);
        assertTrue("The created converter should be a ReplacingCompositeConverter",
                result instanceof ReplacingCompositeConverter);

        // Sanity check: the first option (the regex) should be stored in the converter
        assertEquals("First option (regex) should be set correctly",
                "foo", result.getFirstOption());
    }
}
