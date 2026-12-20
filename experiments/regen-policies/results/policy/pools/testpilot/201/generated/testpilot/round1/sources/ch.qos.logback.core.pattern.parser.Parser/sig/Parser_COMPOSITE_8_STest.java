package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_COMPOSITE_8_STest {

    @Test
    public void testCOMPOSITE() {
        // The pattern string is irrelevant for the COMPOSITE method itself.
        Parser parser = new Parser("");

        // 1. Known composite keyword "replace" should yield a FormattingNode whose
        //    converter is an instance of ReplacingCompositeConverter.
        Parser.FormattingNode replaceNode = parser.COMPOSITE("replace");
        assertNotNull("FormattingNode for 'replace' must not be null", replaceNode);
        assertTrue("Converter for 'replace' must be a ReplacingCompositeConverter",
                replaceNode.converter instanceof ReplacingCompositeConverter);

        // 2. Known composite keyword "nop" (identity) should yield a FormattingNode whose
        //    converter is an instance of IdentityCompositeConverter.
        Parser.FormattingNode nopNode = parser.COMPOSITE("nop");
        assertNotNull("FormattingNode for 'nop' must not be null", nopNode);
        assertTrue("Converter for 'nop' must be an IdentityCompositeConverter",
                nopNode.converter instanceof IdentityCompositeConverter);

        // 3. Unknown composite keyword must result in a ScanException.
        try {
            parser.COMPOSITE("unknownComposite");
            fail("Expected ScanException for unknown composite keyword");
        } catch (ScanException e) {
            // Expected path – verify the message contains the unknown keyword.
            assertTrue("Exception message should mention the unknown keyword",
                    e.getMessage().contains("unknownComposite"));
        }
    }
}
