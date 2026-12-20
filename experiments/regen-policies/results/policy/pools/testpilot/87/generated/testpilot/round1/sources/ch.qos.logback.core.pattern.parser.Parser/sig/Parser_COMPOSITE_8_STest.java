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
     * Verifies that the {@code COMPOSITE} method returns a {@link Parser.FormattingNode}
     * whose internal {@code converter} is of the expected type:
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
        Parser.FormattingNode replaceNode = parser.COMPOSITE("replace");
        Object replaceConverter = getConverterField(replaceNode);
        assertThat("Converter for keyword \"replace\" should be ReplacingCompositeConverter",
                replaceConverter, Matchers.instanceOf(ReplacingCompositeConverter.class));

        // 2. Unknown composite keyword – should fall back to IdentityCompositeConverter
        Parser.FormattingNode unknownNode = parser.COMPOSITE("unknownKeyword");
        Object unknownConverter = getConverterField(unknownNode);
        assertThat("Converter for unknown keyword should be IdentityCompositeConverter",
                unknownConverter, Matchers.instanceOf(IdentityCompositeConverter.class));
    }

    /**
     * Uses reflection to obtain the {@code converter} field from a {@link Parser.FormattingNode}.
     *
     * @param node the formatting node
     * @return the converter instance stored inside the node
     * @throws NoSuchFieldException   if the field cannot be found
     * @throws IllegalAccessException if the field cannot be accessed
     */
    private static Object getConverterField(Parser.FormattingNode node)
            throws NoSuchFieldException, IllegalAccessException {
        java.lang.reflect.Field f = Parser.FormattingNode.class.getDeclaredField("converter");
        f.setAccessible(true);
        return f.get(node);
    }
}
