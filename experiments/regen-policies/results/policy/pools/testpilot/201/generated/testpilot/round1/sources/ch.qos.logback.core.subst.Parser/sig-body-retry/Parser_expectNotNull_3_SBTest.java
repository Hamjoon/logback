package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

public class Parser_expectNotNull_3_SBTest {

    @Test
    public void testExpectNotNull() {
        // Arrange
        List<Parser.Token> tokenList = Collections.emptyList();
        Parser parser = new Parser(tokenList);
        String expected = "identifier";

        // Act & Assert – null token should cause IllegalArgumentException with proper message
        try {
            parser.expectNotNull(null, expected);
            fail("Expected IllegalArgumentException when token is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString(expected));
        }

        // Act & Assert – non‑null token should NOT throw any exception
        Parser.Token token = Mockito.mock(Parser.Token.class);
        // No exception expected; if one is thrown the test will fail automatically
        parser.expectNotNull(token, expected);
    }
}
