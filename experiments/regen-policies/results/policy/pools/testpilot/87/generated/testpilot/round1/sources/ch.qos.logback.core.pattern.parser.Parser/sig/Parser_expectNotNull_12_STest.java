package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link Parser#expectNotNull(Token, String)}.
 */
public class Parser_expectNotNull_12_STest {

    @Test
    public void testExpectNotNull() throws Exception {
        // Create a Parser instance – the concrete implementation does not matter for this test.
        Parser parser = new Parser("%msg");

        // Obtain the (protected) expectNotNull method via reflection.
        Method expectNotNull = Parser.class.getDeclaredMethod("expectNotNull", Token.class, String.class);
        expectNotNull.setAccessible(true);

        // 1. When the token is non‑null the method must return normally (no exception).
        Token dummyToken = new Token(Token.LITERAL, "dummy"); // any valid token
        try {
            expectNotNull.invoke(parser, dummyToken, "any");
        } catch (Throwable t) {
            fail("expectNotNull threw an exception for a non‑null token: " + t);
        }

        // 2. When the token is null the method must throw an IllegalStateException
        //    whose message contains the supplied expected description.
        String expectedDescription = "myExpectedToken";
        try {
            expectNotNull.invoke(parser, null, expectedDescription);
            fail("Expected IllegalStateException was not thrown for a null token");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // The actual exception is wrapped inside InvocationTargetException.
            Throwable cause = ite.getCause();
            assertTrue("Expected IllegalStateException, got: " + cause,
                       cause instanceof IllegalStateException);
            assertTrue("Exception message should contain the expected description",
                       cause.getMessage().contains(expectedDescription));
        }
    }
}
