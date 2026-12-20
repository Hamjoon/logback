package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link Parser#COMPOSITE(String)}.
 */
public class Parser_COMPOSITE_8_STest {

    @Test
    public void testCOMPOSITE() throws Exception {
        // Create a parser instance – the pattern itself is irrelevant for COMPOSITE.
        Parser parser = new Parser("%msg");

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
