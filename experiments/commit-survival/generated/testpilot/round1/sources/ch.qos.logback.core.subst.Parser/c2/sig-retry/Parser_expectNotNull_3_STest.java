package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;

/**
 * Fixed test for {@link Parser#expectNotNull(Parser.Token, String)}.
 *
 * <p>The original test failed because {@link Parser} does not have a no‑arg
 * constructor – it requires a {@code List<Token>} – and the inner class
 * {@code Token} is not a mockable type in this context.  The test now creates
 * a {@code Parser} instance with an empty token list and constructs a real
 * {@code Token} object using its public constructor.</p>
 */
public class Parser_expectNotNull_3_STest {

    @Test
    public void testExpectNotNull() {
        // Arrange: create a Parser with an empty token list (the list is not used
        // by expectNotNull, but the constructor requires it).
        Parser parser = new Parser(Collections.emptyList());

        // Create a non‑null token.  The concrete values of type/value are irrelevant
        // for the expectNotNull contract – any instance will do.
        Parser.Token nonNullToken = new Parser.Token(0, "dummy");

        String expectedName = "myToken";

        // Act & Assert – non‑null token should pass without throwing an exception.
        parser.expectNotNull(nonNullToken, expectedName);

        // Act & Assert – null token should cause ScanException with the expected
        // message fragment.
        try {
            parser.expectNotNull(null, expectedName);
            fail("Expected ScanException to be thrown when token is null");
        } catch (ScanException e) {
            // Verify that the exception message contains the expected token name.
            assertThat(e.getMessage(), Matchers.containsString(expectedName));
        }
    }
}
