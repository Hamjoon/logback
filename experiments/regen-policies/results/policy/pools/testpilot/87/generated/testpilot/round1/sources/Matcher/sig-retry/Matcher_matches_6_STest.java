package ch.qos.logback.core.boolex;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Matcher_matches_6_STest {

    @Test
    public void testMatches() throws EvaluationException {
        // Arrange – create a Matcher that evaluates a simple Janino expression.
        Matcher matcher = new Matcher();
        matcher.setContext(new ContextBase());

        /*
         * In the version of Logback used for this project the method that
         * supplies the Janino expression is called `setExpressionString`
         * (the older `setExpression` method no longer exists).  Using the
         * correct API restores compilation.
         */
        matcher.setExpressionString("return input != null && input.length() > 3;");

        matcher.start();

        try {
            // Act & Assert – strings that satisfy the expression.
            assertTrue("String \"abcd\" should match (length 4)", matcher.matches("abcd"));
            assertTrue("String \"12345\" should match (length 5)", matcher.matches("12345"));

            // Act & Assert – strings that do NOT satisfy the expression.
            assertFalse("String \"ab\" should not match (length 2)", matcher.matches("ab"));
            assertFalse("Null input should not match", matcher.matches(null));
        } finally {
            // Clean‑up.
            matcher.stop();
        }
    }
}
