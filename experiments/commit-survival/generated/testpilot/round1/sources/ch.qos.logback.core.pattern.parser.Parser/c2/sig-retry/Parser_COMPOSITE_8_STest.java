package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Parser#COMPOSITE(String)}.
 *
 * The original test failed because {@link Parser#COMPOSITE(String)} expects the
 * pattern to contain a pair of parentheses after the composite keyword.  The
 * pattern used in the failing test ("%msg") did not contain these parentheses,
 * causing a {@link ScanException} with the message “Expecting RIGHT_PARENTHESIS
 * token but got null”.
 *
 * This fixed version supplies a minimal pattern that satisfies the parser’s
 * expectations – the composite keyword followed by an empty pair of
 * parentheses – and then verifies that the returned {@code FormattingNode}
 * contains a {@link ReplacingCompositeConverter}.  It also checks that an
 * unknown keyword still triggers a {@code ScanException}.
 */
public class Parser_COMPOSITE_8_STest {

    @Test
    public void testCOMPOSITE() throws Exception {
        // The pattern must contain the composite keyword followed by '(' and ')'.
        // An empty pair of parentheses is sufficient for the parser to succeed.
        Parser parser = new Parser("replace()");

        // 1. Verify that a known composite keyword returns a FormattingNode whose
        //    converter is an instance of the expected class (ReplacingCompositeConverter).
        Object node = parser.COMPOSITE("replace");
        assertNotNull("COMPOSITE should not return null for a valid keyword", node);

        // The returned object is an inner class of Parser (Parser.FormattingNode).
        // Access its private 'converter' field via reflection.
        Field converterField = node.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        Object converter = converterField.get(node);
        assertNotNull("Converter inside FormattingNode must not be null", converter);
        assertTrue("Converter should be a ReplacingCompositeConverter for keyword 'replace'",
                converter instanceof ReplacingCompositeConverter);

        // 2. Verify that an unknown keyword causes a ScanException.
        try {
            parser.COMPOSITE("nonexistentKeyword");
            fail("Expected ScanException for an unknown composite keyword");
        } catch (ScanException e) {
            // Expected path – ensure the message mentions the unknown keyword.
            assertThat(e.getMessage(), Matchers.containsString("nonexistentKeyword"));
        }
    }
}
