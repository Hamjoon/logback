package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link Parser#expectNotNull(Parser.Token, String)}.
 */
public class Parser_expectNotNull_12_STest {

    @Test
    public void testExpectNotNull() throws Exception {
        // Create a Parser instance – the pattern itself is irrelevant for this test.
        Parser parser = new Parser("%msg");

        // Obtain the protected method via reflection.
        Method expectNotNull = Parser.class.getDeclaredMethod("expectNotNull", Parser.Token.class, String.class);
        expectNotNull.setAccessible(true);

        // --------------------------------------------------------------------
        // 1) When the token is non‑null the method must simply return (no exception).
        // --------------------------------------------------------------------
        Parser.Token nonNullToken = new Parser.Token(Parser.Token.Type.LITERAL, "dummy");
        // invoke should not throw any exception
        expectNotNull.invoke(parser, nonNullToken, "any");

        // --------------------------------------------------------------------
        // 2) When the token is null the method must throw an IllegalArgumentException
        //    whose message contains the supplied expected description.
        // --------------------------------------------------------------------
        String expectedDescription = "myExpectedToken";
        try {
            expectNotNull.invoke(parser, null, expectedDescription);
            fail("Expected IllegalArgumentException to be thrown for a null token");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // The reflective call wraps the actual exception.
            Throwable cause = ite.getCause();
            assertTrue("Expected IllegalArgumentException", cause instanceof IllegalArgumentException);
            String msg = cause.getMessage();
            assertNotNull("Exception message should not be null", msg);
            assertTrue("Exception message should contain the expected description",
                    msg.contains(expectedDescription));
        }
    }
}
