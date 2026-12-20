package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link Parser#expectNotNull(Parser.Token, String)}.
 *
 * The original test failed because {@code Parser.Token} is a private
 * inner class and therefore cannot be referenced directly from the test
 * source.  The test now creates a {@code Token} instance and invokes
 * {@code expectNotNull} via reflection, which works regardless of the
 * visibility of the inner class.
 */
public class Parser_expectNotNull_12_STest {

    @Test
    public void testExpectNotNull() throws Exception {
        // 1. Create a Parser instance – the pattern string is irrelevant for this test.
        Parser parser = new Parser("dummy-pattern");

        // --------------------------------------------------------------------
        // 2. Build a non‑null Token instance via reflection.
        // --------------------------------------------------------------------
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.pattern.parser.Parser$Token");
        Constructor<?> tokenCtor = tokenClass.getDeclaredConstructor(int.class, String.class, int.class, int.class);
        tokenCtor.setAccessible(true);
        Object goodToken = tokenCtor.newInstance(0, "value", 0, 5);

        // --------------------------------------------------------------------
        // 3. Invoke expectNotNull with the non‑null token.
        // --------------------------------------------------------------------
        Method expectNotNullMethod = Parser.class.getDeclaredMethod("expectNotNull", tokenClass, String.class);
        expectNotNullMethod.setAccessible(true);
        try {
            expectNotNullMethod.invoke(parser, goodToken, "goodToken");
        } catch (InvocationTargetException ite) {
            // The underlying method threw an exception – the test should fail.
            fail("expectNotNull threw an exception for a non‑null token: " + ite.getTargetException());
        }

        // --------------------------------------------------------------------
        // 4. Verify that a null token triggers an IllegalStateException with the expected message.
        // --------------------------------------------------------------------
        String expectedMessagePart = "expectedToken";
        try {
            expectNotNullMethod.invoke(parser, null, expectedMessagePart);
            fail("expectNotNull did not throw an exception for a null token");
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getTargetException();
            assertTrue("Expected IllegalStateException", cause instanceof IllegalStateException);
            assertTrue("Exception message should contain the expected token description",
                    cause.getMessage().contains(expectedMessagePart));
        }
    }
}
