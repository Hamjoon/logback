package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Parser#COMPOSITE(String)}.
 */
public class Parser_COMPOSITE_8_STest {

    /**
     * Verifies that the {@code COMPOSITE} method returns a {@link Parser}'s internal formatting node
     * whose {@code converter} field is of the expected type:
     * <ul>
     *   <li>keyword {@code "replace"} → {@link ReplacingCompositeConverter}</li>
     *   <li>any other keyword → {@link IdentityCompositeConverter}</li>
     * </ul>
     */
    @Test
    public void testCOMPOSITE() throws ScanException, NoSuchFieldException, IllegalAccessException {
        // The pattern supplied to the parser is irrelevant for this test.
        Parser parser = new Parser("%msg");

        // 1. Known composite keyword "replace"
        Object replaceNode = parser.COMPOSITE("replace");
        Object replaceConverter = getConverterField(replaceNode);
        assertThat("Converter for keyword \"replace\" should be ReplacingCompositeConverter",
                replaceConverter, Matchers.instanceOf(ReplacingCompositeConverter.class));

        // 2. Unknown composite keyword – should fall back to IdentityCompositeConverter
        Object unknownNode = parser.COMPOSITE("unknownKeyword");
        Object unknownConverter = getConverterField(unknownNode);
        assertThat("Converter for unknown keyword should be IdentityCompositeConverter",
                unknownConverter, Matchers.instanceOf(IdentityCompositeConverter.class));
    }

    /**
     * Uses reflection to obtain the {@code converter} field from a formatting node returned by
     * {@link Parser#COMPOSITE(String)}.
     *
     * @param node the formatting node instance
     * @return the converter instance stored inside the node
     * @throws NoSuchFieldException   if the field cannot be found
     * @throws IllegalAccessException if the field cannot be accessed
     */
    private static Object getConverterField(Object node)
            throws NoSuchFieldException, IllegalAccessException {
        // The concrete class is a private inner class of Parser (e.g., Parser$FormattingNode).
        java.lang.reflect.Field f = node.getClass().getDeclaredField("converter");
        f.setAccessible(true);
        return f.get(node);
    }
}
