package ch.qos.logback.core.pattern.parser;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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

// ch.qos.logback.core.pattern.parser.Parser
// Token getCurentToken()
public class Parser_getCurentToken_10_STest {

    @Test
    public void testGetCurentToken() {
        // Create a parser for a simple pattern containing a converter (%msg) and a literal newline (%n)
        Parser parser = new Parser("%msg%n", new RegularEscapeUtil());

        // Before any token is read the current token should be null
        assertNull("Current token should be null before parsing starts", parser.getCurentToken());

        // Read the first token (the %msg converter)
        Parser.Token firstToken = parser.nextToken();
        assertNotNull("First token must not be null", firstToken);
        // After reading, getCurentToken must return the same instance
        assertSame("Current token must be the first token just read", firstToken, parser.getCurentToken());

        // Read the second token (the %n literal newline)
        Parser.Token secondToken = parser.nextToken();
        assertNotNull("Second token must not be null", secondToken);
        assertSame("Current token must be the second token just read", secondToken, parser.getCurentToken());

        // Read the EOF token – the parser signals the end of the pattern
        Parser.Token eofToken = parser.nextToken();
        assertNotNull("EOF token must not be null", eofToken);
        // The token type for EOF is defined as Parser.Token.EOF; verify we indeed reached EOF
        assertEquals("Token type should be EOF", Parser.Token.EOF, eofToken.getType());
        // getCurentToken must now return the EOF token
        assertSame("Current token must be the EOF token after the last read", eofToken, parser.getCurentToken());
    }
}
