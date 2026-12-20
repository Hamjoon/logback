package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_SINGLE_7_SBTest {

    @Test
    public void testSINGLE() throws ScanException {
        // ----------- case 1 : keyword without options -------------
        Parser parserNoOption = new Parser("%msg");
        // parsing the whole pattern forces SINGLE() to be exercised internally
        Parser.Node rootNoOption = parserNoOption.parse();

        // the root node is a composite node that holds the parsed children
        assertTrue(rootNoOption instanceof Parser.CompositeNode);
        Parser.CompositeNode compositeNoOption = (Parser.CompositeNode) rootNoOption;

        // there should be exactly one child – a SimpleKeywordNode for "msg"
        assertEquals(1, compositeNoOption.getChildren().size());
        SimpleKeywordNode keywordNodeNoOption = (SimpleKeywordNode) compositeNoOption.getChildren().get(0);

        // verify the keyword and that no options were attached
        assertEquals("msg", keywordNodeNoOption.getKeyword());
        assertTrue(keywordNodeNoOption.getOptions() == null || keywordNodeNoOption.getOptions().isEmpty());

        // ----------- case 2 : keyword with a single option -------------
        Parser parserWithOption = new Parser("%date{HH:mm:ss}");
        Parser.Node rootWithOption = parserWithOption.parse();

        assertTrue(rootWithOption instanceof Parser.CompositeNode);
        Parser.CompositeNode compositeWithOption = (Parser.CompositeNode) rootWithOption;

        // again we expect a single SimpleKeywordNode, this time with an option
        assertEquals(1, compositeWithOption.getChildren().size());
        SimpleKeywordNode keywordNodeWithOption = (SimpleKeywordNode) compositeWithOption.getChildren().get(0);

        // verify the keyword
        assertEquals("date", keywordNodeWithOption.getKeyword());

        // verify that the option list contains exactly the supplied format string
        assertNotNull(keywordNodeWithOption.getOptions());
        assertEquals(1, keywordNodeWithOption.getOptions().size());
        assertEquals("HH:mm:ss", keywordNodeWithOption.getOptions().get(0));
    }
}
