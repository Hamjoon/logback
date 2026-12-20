package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_COMPOSITE_8_SBTest {

    @Test
    public void testCOMPOSITE() throws Exception {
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

        // Use reflection to access the private fields (keyword, childNode, options)
        Field keywordField = CompositeNode.class.getDeclaredField("keyword");
        keywordField.setAccessible(true);
        String actualKeyword = (String) keywordField.get(composite);
        assertEquals("Keyword should be set", "replace", actualKeyword);

        Field childField = CompositeNode.class.getDeclaredField("childNode");
        childField.setAccessible(true);
        FormattingNode actualChild = (FormattingNode) childField.get(composite);
        assertSame("Child node should be the one returned by E()", childNode, actualChild);

        Field optionsField = CompositeNode.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> actualOptions = (List<String>) optionsField.get(composite);
        assertEquals("Options should be transferred from the OPTION token", expectedOptions, actualOptions);

        // Verify that no error was recorded during successful parsing
        Mockito.verify(parser, Mockito.never()).addError(Mockito.anyString());
    }
}
