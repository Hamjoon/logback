package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Token;
import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.FormattingNode;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_COMPOSITE_8_SBTest {

    @Test
    public void testCOMPOSITE() throws ScanException {
        // Arrange – create a spy of Parser and stub the collaborators
        Parser parser = Mockito.spy(new Parser(""));

        // stub the child node that E() should return
        FormattingNode childNode = Mockito.mock(FormattingNode.class);
        Mockito.doReturn(childNode).when(parser).E();

        // stub the token that getNextToken() should return (RIGHT_PARENTHESIS)
        Token rightParenToken = Mockito.mock(Token.class);
        Mockito.when(rightParenToken.getType()).thenReturn(Token.RIGHT_PARENTHESIS);
        Mockito.doReturn(rightParenToken).when(parser).getNextToken();

        // stub the current token that getCurentToken() should return (OPTION)
        Token optionToken = Mockito.mock(Token.class);
        Mockito.when(optionToken.getType()).thenReturn(Token.OPTION);
        List<String> expectedOptions = Arrays.asList("opt1", "opt2");
        Mockito.when(optionToken.getOptionsList()).thenReturn(expectedOptions);
        Mockito.doReturn(optionToken).when(parser).getCurentToken();

        // Act – invoke the method under test
        FormattingNode result = parser.COMPOSITE("replace");

        // Assert – verify the returned CompositeNode is correctly populated
        assertTrue("Result should be a CompositeNode", result instanceof CompositeNode);
        CompositeNode composite = (CompositeNode) result;

        assertEquals("Keyword should be set", "replace", composite.getKeyword());
        assertSame("Child node should be the one returned by E()", childNode, composite.getChildNode());
        assertEquals("Options should be transferred from the OPTION token", expectedOptions, composite.getOptions());

        // Verify that no error was recorded during successful parsing
        Mockito.verify(parser, Mockito.never()).addError(Mockito.anyString());
    }
}
