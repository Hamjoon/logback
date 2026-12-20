package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Compiler;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.parser.CompositeNode;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import org.mockito.Mockito;

/**
 * Tests for {@link Compiler#createCompositeConverter(ch.qos.logback.core.pattern.parser.CompositeNode)}.
 */
public class Compiler_createCompositeConverter_3_SDTest {

    @Test
    public void testCreateCompositeConverter() {
        // Arrange: create a Compiler instance (raw type is sufficient for the test)
        Compiler<Object> compiler = new Compiler<>();

        // Mock a CompositeNode that represents a "replace" composite converter
        CompositeNode mockNode = Mockito.mock(CompositeNode.class);
        Mockito.when(mockNode.getName()).thenReturn("replace");
        // No child converters – an empty list is acceptable for this test
        Mockito.when(mockNode.getChildren()).thenReturn(Collections.emptyList());
        // The "replace" converter expects two options: a regex and a replacement string
        Mockito.when(mockNode.getOptions()).thenReturn(Arrays.asList("foo", "bar"));

        // Act: invoke the method under test
        CompositeConverter<Object> result = compiler.createCompositeConverter(mockNode);

        // Assert: a non‑null converter of the expected concrete type is returned
        assertNotNull("The created converter should not be null", result);
        assertTrue("The created converter should be a ReplacingCompositeConverter",
                result instanceof ReplacingCompositeConverter);

        // Additional sanity check: the options supplied to the node are stored in the converter
        // (CompositeConverter stores the option list via setOptionList; we can retrieve it via getFirstOption)
        assertEquals("First option (regex) should be set correctly",
                "foo", result.getFirstOption());
        assertEquals("Second option (replacement) should be set correctly",
                "bar", result.getOptionList().get(1));
    }
}
