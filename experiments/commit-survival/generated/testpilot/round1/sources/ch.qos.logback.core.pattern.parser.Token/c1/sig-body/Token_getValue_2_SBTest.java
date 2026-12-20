package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Token_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // Arrange
        String expected = "sampleValue";
        Token token = new Token(Token.LITERAL, expected);
        // Act
        String actual = token.getValue();
        // Assert
        assertThat(actual, Matchers.is(expected));
    }
}
