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
import java.util.List;

/**
 * Tests for {@link Parser#SINGLE()}.
 */
public class Parser_SINGLE_7_SBTest {

    @Test
    public void testSINGLE() throws ScanException {
        // Pattern with a keyword and a single option.
        Parser parser = new Parser("%msg{length=5}");

        // Invoke the package‑private SINGLE() method.
        Parser.FormattingNode node = parser.SINGLE();

        // Verify that the returned node is a SimpleKeywordNode.
        assertTrue("Returned node should be a SimpleKeywordNode",
                node instanceof Parser.SimpleKeywordNode);

        Parser.SimpleKeywordNode keywordNode = (Parser.SimpleKeywordNode) node;

        // The keyword extracted from the pattern must be "msg".
        assertEquals("Keyword should be 'msg'", "msg", keywordNode.getKeyword());

        // Options list should contain exactly one entry: "length=5".
        List<String> options = keywordNode.getOptions();
        assertNotNull("Options list should not be null", options);
        assertEquals("Options list size", 1, options.size());
        assertEquals("Option value", "length=5", options.get(0));
    }
}
