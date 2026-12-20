package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.parser.Parser.FormattingNode;
import ch.qos.logback.core.pattern.parser.Parser.Node;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_C_6_STest {

    @Test
    public void testC() throws ScanException {
        // 1. Pattern with an option (depth)
        Parser parserWithOption = new Parser("%C{2}");
        Node rootWithOption = parserWithOption.parse();               // parse the whole pattern
        List<Node> childrenWithOption = rootWithOption.getChildren();
        assertEquals("Pattern should produce exactly one node", 1, childrenWithOption.size());

        Node firstWithOption = childrenWithOption.get(0);
        assertTrue("Node should be a FormattingNode", firstWithOption instanceof FormattingNode);
        FormattingNode fmtNodeWithOption = (FormattingNode) firstWithOption;

        // Verify the conversion word
        assertEquals("Conversion word must be 'C'", "C", fmtNodeWithOption.getConverterClassName());

        // Verify the option list contains the supplied depth
        List<String> optionsWithOption = fmtNodeWithOption.getOptions();
        assertEquals("There should be exactly one option", 1, optionsWithOption.size());
        assertEquals("Option should be the depth value '2'", "2", optionsWithOption.get(0));

        // 2. Pattern without an option
        Parser parserWithoutOption = new Parser("%C");
        Node rootWithoutOption = parserWithoutOption.parse();
        List<Node> childrenWithoutOption = rootWithoutOption.getChildren();
        assertEquals("Pattern should produce exactly one node", 1, childrenWithoutOption.size());

        Node firstWithoutOption = childrenWithoutOption.get(0);
        assertTrue("Node should be a FormattingNode", firstWithoutOption instanceof FormattingNode);
        FormattingNode fmtNodeWithoutOption = (FormattingNode) firstWithoutOption;

        // Verify the conversion word again
        assertEquals("Conversion word must be 'C'", "C", fmtNodeWithoutOption.getConverterClassName());

        // Verify that no options are present
        List<String> optionsWithoutOption = fmtNodeWithoutOption.getOptions();
        assertTrue("Options list should be empty when no option is supplied", optionsWithoutOption.isEmpty());
    }
}
