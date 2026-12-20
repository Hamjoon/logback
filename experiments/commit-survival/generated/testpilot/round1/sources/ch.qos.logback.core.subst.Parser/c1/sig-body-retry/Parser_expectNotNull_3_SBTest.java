package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/**
 * Fixed version of {@code Parser_expectNotNull_3_SBTest}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code Parser.Token} is not a public type, so it cannot be referenced directly.</li>
 *   <li>{@code Parser} does not have a no‑arg constructor; it requires a {@code List<Token>}.</li>
 * </ul>
 *
 * <p>This version uses reflection to obtain the {@code Token} class, creates a dummy instance,
 * and invokes {@code expectNotNull} via reflection. It also supplies an empty token list to the
 * {@code Parser} constructor, which satisfies the required argument.
 */
public class Parser_expectNotNull_3_SBTest {

    @Test
    public void testExpectNotNull() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a Parser instance (it requires a List<Token> argument)
        // -----------------------------------------------------------------
        List<?> emptyTokenList = Collections.emptyList(); // raw list is fine for the constructor
        Parser parser = new Parser(emptyTokenList);

        // -----------------------------------------------------------------
        // Obtain the (non‑public) Token class via reflection
        // -----------------------------------------------------------------
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.subst.Parser$Token");

        // Create a dummy (non‑null) token instance using the default constructor
        Object nonNullToken = tokenClass.getDeclaredConstructor().newInstance();

        // Locate the expectNotNull method (signature: expectNotNull(Token, String))
        Method expectNotNullMethod = Parser.class.getMethod("expectNotNull", tokenClass, String.class);

        // -----------------------------------------------------------------
        // 1) Non‑null token: should pass without throwing any exception
        // -----------------------------------------------------------------
        // The invoke call will throw an InvocationTargetException only if the
        // underlying method throws; we expect no exception here.
        expectNotNullMethod.invoke(parser, nonNullToken, "any");

        // -----------------------------------------------------------------
        // 2) Null token: should throw IllegalArgumentException with the correct message
        // -----------------------------------------------------------------
        try {
            expectNotNullMethod.invoke(parser, null, "myToken");
            fail("Expected IllegalArgumentException to be thrown when token is null");
        } catch (InvocationTargetException ite) {
            // The actual exception thrown by expectNotNull is wrapped inside
            // InvocationTargetException
            Throwable cause = ite.getCause();
            assertTrue("Expected IllegalArgumentException", cause instanceof IllegalArgumentException);
            assertThat(cause.getMessage(),
                    Matchers.equalTo("All tokens consumed but was expecting \"myToken\""));
        }
    }
}
