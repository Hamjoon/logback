package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests for {@link Parser#expectNotNull(Parser.Token, String)}.
 */
public class Parser_expectNotNull_12_STest {

    @Test
    public void testExpectNotNull() throws Exception {
        // Create a Parser instance – the pattern itself is irrelevant for this test.
        Parser parser = new Parser("%msg");

        // --------------------------------------------------------------------
        // 1) Obtain the private inner class Parser.Token and its Type enum via reflection.
        // --------------------------------------------------------------------
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.pattern.parser.Parser$Token");
        Class<?> tokenTypeClass = Class.forName("ch.qos.logback.core.pattern.parser.Parser$Token$Type");

        // Get the enum constant LITERAL (any constant works for the test).
        Object literalEnum = Enum.valueOf((Class<Enum>) tokenTypeClass, "LITERAL");

        // Build a non‑null Token instance using the private constructor.
        Constructor<?> tokenCtor = tokenClass.getDeclaredConstructor(tokenTypeClass, String.class);
        tokenCtor.setAccessible(true);
        Object nonNullToken = tokenCtor.newInstance(literalEnum, "dummy");

        // --------------------------------------------------------------------
        // 2) Obtain the protected method expectNotNull via reflection.
        // --------------------------------------------------------------------
        Method expectNotNull = Parser.class.getDeclaredMethod("expectNotNull", tokenClass, String.class);
        expectNotNull.setAccessible(true);

        // --------------------------------------------------------------------
        // 3) When the token is non‑null the method must simply return (no exception).
        // --------------------------------------------------------------------
        expectNotNull.invoke(parser, nonNullToken, "any");

        // --------------------------------------------------------------------
        // 4) When the token is null the method must throw an IllegalArgumentException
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
