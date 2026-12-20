package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Parser_COMPOSITE_8_STest {

    /**
     * Helper that extracts the value of a (possibly private) field from an object.
     */
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to retrieve field '" + fieldName + "' from " + target, e);
        }
    }

    @Test
    public void testCOMPOSITE() throws Exception {
        // The pattern string is irrelevant for the COMPOSITE method itself.
        Parser parser = new Parser("");

        // 1. Known composite keyword "replace" should yield a FormattingNode whose
        //    converter is an instance of ReplacingCompositeConverter.
        Object replaceNode = parser.COMPOSITE("replace");
        assertNotNull("FormattingNode for 'replace' must not be null", replaceNode);
        Object replaceConverter = getField(replaceNode, "converter");
        assertTrue("Converter for 'replace' must be a ReplacingCompositeConverter",
                replaceConverter instanceof ReplacingCompositeConverter);

        // 2. Known composite keyword "nop" (identity) should yield a FormattingNode whose
        //    converter is an instance of IdentityCompositeConverter.
        Object nopNode = parser.COMPOSITE("nop");
        assertNotNull("FormattingNode for 'nop' must not be null", nopNode);
        Object nopConverter = getField(nopNode, "converter");
        assertTrue("Converter for 'nop' must be an IdentityCompositeConverter",
                nopConverter instanceof IdentityCompositeConverter);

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
