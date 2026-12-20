package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Token;
import ch.qos.logback.core.pattern.parser.FormattingNode;
import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link Parser#COMPOSITE(String)}.
 */
public class Parser_COMPOSITE_8_SBTest {

    /**
     * A minimal {@link Parser} implementation that allows us to inject the
     * tokens and the node returned by {@code E()}.
     */
    private static class TestParser extends Parser {
        private final Token nextToken;
        private final Token curToken;
        private final Parser.Node eNode;

        TestParser(Token nextToken, Token curToken, Parser.Node eNode) {
            // Use the simplest constructor of Parser – a dummy pattern string.
            super("");
            this.nextToken = nextToken;
            this.curToken = curToken;
            this.eNode = eNode;
        }

        @Override
        protected Parser.Node E() {
            return eNode;
        }

        @Override
        protected Token getNextToken() {
            return nextToken;
        }

        @Override
        protected Token getCurrentToken() {
            return curToken;
        }

        @Override
        protected void advanceTokenPointer() {
            // No state to advance in this test double.
        }

        @Override
        public void addError(String msg) {
            // Errors are not needed for the assertions in this test.
        }
    }

    @Test
    public void testCOMPOSITE() throws Exception {
        // -----------------------------------------------------------------
        // Successful parsing – a right parenthesis followed by an OPTION token
        // -----------------------------------------------------------------
        Parser.Node childNode = Mockito.mock(Parser.Node.class);

        Token rightParen = Mockito.mock(Token.class);
        Mockito.when(rightParen.getType()).thenReturn(Token.RIGHT_PARENTHESIS);

        Token optionToken = Mockito.mock(Token.class);
        Mockito.when(optionToken.getType()).thenReturn(Token.OPTION);
        List<String> expectedOptions = Arrays.asList("optA", "optB");
        Mockito.when(optionToken.getOptionsList()).thenReturn(expectedOptions);

        TestParser parser = new TestParser(rightParen, optionToken, childNode);
        FormattingNode fn = parser.COMPOSITE("myKeyword");

        assertTrue("Result should be a CompositeNode", fn instanceof CompositeNode);
        CompositeNode composite = (CompositeNode) fn;

        // Verify the child node was set correctly.
        Field childField = CompositeNode.class.getDeclaredField("childNode");
        childField.setAccessible(true);
        assertSame("Child node should be the one returned by E()", childNode, childField.get(composite));

        // Verify the options list was transferred.
        Field optionsField = CompositeNode.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> actualOptions = (List<String>) optionsField.get(composite);
        assertEquals("Options should match those supplied by the OPTION token", expectedOptions, actualOptions);

        // ---------------------------------------------------------------
        // Error case – token after the child node is NOT a right parenthesis
        // ---------------------------------------------------------------
        Token badToken = Mockito.mock(Token.class);
        // any value that is not Token.RIGHT_PARENTHESIS
        Mockito.when(badToken.getType()).thenReturn(-1);

        TestParser errorParser = new TestParser(badToken, null, childNode);
        try {
            errorParser.COMPOSITE("badKeyword");
            fail("Expected ScanException because the next token is not RIGHT_PARENTHESIS");
        } catch (ScanException e) {
            assertThat(e.getMessage(), containsString("Expecting RIGHT_PARENTHESIS token"));
        }
    }
}
