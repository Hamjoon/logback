package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.NopexConverter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_SINGLE_7_STest {

    @Test
    public void testSINGLE() throws Exception {
        // 1. Normal case – a pattern that contains a single known conversion word.
        Parser parser = new Parser("%nopex", new RegularEscapeUtil());
        Parser.FormattingNode node = parser.SINGLE(); // method under test
        assertNotNull("FormattingNode must not be null", node);

        Converter<?> converter = node.getConverter();
        assertNotNull("Converter inside FormattingNode must not be null", converter);
        assertEquals("Converter class should be NopexConverter",
                NopexConverter.class, converter.getClass());

        // 2. Edge case – an empty pattern should result in a ScanException.
        Parser emptyParser = new Parser("", new RegularEscapeUtil());
        try {
            emptyParser.SINGLE();
            fail("Expected ScanException for empty pattern");
        } catch (ScanException e) {
            // Expected path – verify that the exception message mentions the pattern is empty.
            assertTrue(e.getMessage().contains("empty"));
        }
    }
}
