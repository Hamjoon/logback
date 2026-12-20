package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link Parser#expectNotNull(Parser.Token, String)}.
 */
public class Parser_expectNotNull_12_STest {

    @Test
    public void testExpectNotNull() throws Exception {
        // Create a Parser instance – the pattern itself is irrelevant for this test.
        Parser parser = new Parser("");

        // -----------------------------------------------------------------
        // 1) When the token is null we expect a ScanException whose message
        //    contains the supplied description.
        // -----------------------------------------------------------------
        String expectedDescription = "myToken";
        try {
            parser.expectNotNull(null, expectedDescription);
            fail("Expected ScanException to be thrown when token is null");
        } catch (ScanException e) {
            // Verify that the exception message mentions the expected description.
            assertThat(e.getMessage(), Matchers.containsString(expectedDescription));
        }

        // -----------------------------------------------------------------
        // 2) When the token is non‑null the method should simply return
        //    without throwing any exception.
        // -----------------------------------------------------------------
        // The Token class inside Parser is package‑private (or private), so we
        // create an instance via reflection instead of referring to it directly.
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.pattern.parser.Parser$Token");
        Object tokenInstance;
        if (Modifier.isStatic(tokenClass.getModifiers())) {
            // static inner class – no outer instance required
            tokenInstance = tokenClass.getDeclaredConstructor().newInstance();
        } else {
            // non‑static inner class – needs the enclosing Parser instance
            tokenInstance = tokenClass.getDeclaredConstructor(Parser.class).newInstance(parser);
        }
        Parser.Token nonNullToken = (Parser.Token) tokenInstance;

        // No exception should be thrown here.
        parser.expectNotNull(nonNullToken, expectedDescription);
    }
}
