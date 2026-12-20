package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class Tokenizer_tokenize_1_STest {

    /**
     * Helper that invokes a no‑arg method by name on the given object via reflection.
     * If the method cannot be found or invoked, the test fails with a clear message.
     */
    private static Object invokeNoArg(Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            return m.invoke(target);
        } catch (Exception e) {
            fail("Reflection error while invoking '" + methodName + "' on " + target.getClass() + ": " + e);
            return null; // unreachable – fail() throws AssertionError
        }
    }

    @Test
    public void testTokenize() {
        // 1) Simple literal – the whole string should be returned as a single literal token
        try {
            Tokenizer literalTokenizer = new Tokenizer("Hello World");
            List<?> literalTokens = literalTokenizer.tokenize();

            assertEquals("Expected exactly one token for a pure literal", 1, literalTokens.size());

            Object token0 = literalTokens.get(0);
            String literal = (String) invokeNoArg(token0, "getLiteral");
            assertEquals("Literal token should contain the original text",
                    "Hello World", literal);
        } catch (ScanException e) {
            fail("Unexpected ScanException for simple literal: " + e.getMessage());
        }

        // 2) String containing a variable – should be split into three tokens:
        //    literal "Hello ", variable token with key "name", literal "!"
        try {
            Tokenizer varTokenizer = new Tokenizer("Hello ${name}!");
            List<?> varTokens = varTokenizer.tokenize();

            assertEquals("Variable expression should be tokenised into three parts", 3, varTokens.size());

            Object first = varTokens.get(0);
            Object second = varTokens.get(1);
            Object third = varTokens.get(2);

            // first token – literal
            String firstLiteral = (String) invokeNoArg(first, "getLiteral");
            assertEquals("First token literal", "Hello ", firstLiteral);

            // second token – variable token (key should be 'name')
            String secondKey = (String) invokeNoArg(second, "getKey");
            assertEquals("Variable token key", "name", secondKey);

            // third token – literal
            String thirdLiteral = (String) invokeNoArg(third, "getLiteral");
            assertEquals("Third token literal", "!", thirdLiteral);
        } catch (ScanException e) {
            fail("Unexpected ScanException for variable expression: " + e.getMessage());
        }
    }
}
