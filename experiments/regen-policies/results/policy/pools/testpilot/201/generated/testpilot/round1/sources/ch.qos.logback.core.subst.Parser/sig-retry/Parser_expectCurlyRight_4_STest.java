package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Parser#expectCurlyRight(Parser.Token)}.
 *
 * The original test tried to instantiate {@code Parser.Token} directly, but in the
 * current Logback version {@code Token} is a private static inner class and the
 * {@code Parser} constructor requires a {@code List<Token>}.  This fixed test
 * creates a {@code Parser} with an empty token list and uses reflection to
 * instantiate the private {@code Token} class, supplying the appropriate type
 * constants defined in {@code Parser}.
 */
public class Parser_expectCurlyRight_4_STest {

    /**
     * Helper that creates a {@code Parser.Token} instance via reflection.
     *
     * @param type  the token type (e.g. {@link Parser#RIGHT_CURLY})
     * @param value the textual representation of the token
     * @return a token instance compatible with {@link Parser#expectCurlyRight}
     */
    private static Object createToken(int type, String value) {
        try {
            // The inner class is named "Parser$Token"
            Class<?> tokenClass = Class.forName("ch.qos.logback.core.subst.Parser$Token");
            Constructor<?> ctor = tokenClass.getDeclaredConstructor(int.class, String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(type, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to create Parser.Token via reflection", e);
        }
    }

    @Test
    public void testExpectCurlyRight() throws Exception {
        // Arrange – a parser instance (the token list is irrelevant for this test)
        List<?> dummyTokenList = new ArrayList<>();
        Parser parser = new Parser(dummyTokenList);

        // Token that represents a right curly brace '}'
        Object rightCurly = createToken(Parser.RIGHT_CURLY, "}");

        // Token that does NOT represent a right curly brace (use LEFT_CURLY)
        Object notRightCurly = createToken(Parser.LEFT_CURLY, "{");

        // Act & Assert – the correct token must NOT raise an exception
        try {
            // The method expects a Parser.Token, but we have an Object created via reflection.
            // Cast is safe because the runtime type is exactly the private inner class.
            parser.expectCurlyRight((Parser.Token) rightCurly);
        } catch (ScanException se) {
            fail("Did not expect a ScanException for a right curly token, but got: " + se.getMessage());
        }

        // Act & Assert – an incorrect token must raise a ScanException
        try {
            parser.expectCurlyRight((Parser.Token) notRightCurly);
            fail("Expected a ScanException because the token is not a right curly brace");
        } catch (ScanException se) {
            // Verify that the exception message mentions the expected character
            assertThat(se.getMessage(), Matchers.containsString("}"));
        }
    }
}
