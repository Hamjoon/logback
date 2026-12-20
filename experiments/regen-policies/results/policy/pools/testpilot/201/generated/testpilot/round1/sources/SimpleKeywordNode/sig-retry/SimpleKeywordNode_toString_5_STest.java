package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link SimpleKeywordNode#toString()}.
 *
 * The original test used constructors that do not exist in the current
 * Logback version.  {@code SimpleKeywordNode} now expects a {@code Token}
 * (or a generic {@code Object}) together with a token type.  In order to
 * exercise the escaped‑keyword behaviour we create a node with the default
 * constructor and then explicitly enable/disable escaping via the
 * {@code setEscape(boolean)} method that is provided by the class.
 */
public class SimpleKeywordNode_toString_5_STest {

    @Test
    public void testToString() {
        // --------------------------------------------------------------------
        // 1. Simple keyword without escape
        // --------------------------------------------------------------------
        Token plainToken = new Token(0, "msg");               // token type is irrelevant here
        SimpleKeywordNode nodePlain = new SimpleKeywordNode(0, plainToken);
        assertEquals("%msg", nodePlain.toString());

        // --------------------------------------------------------------------
        // 2. Simple keyword with escape flag set to true
        // --------------------------------------------------------------------
        Token escapedToken = new Token(0, "msg");
        SimpleKeywordNode nodeEscaped = new SimpleKeywordNode(0, escapedToken);
        nodeEscaped.setEscape(true);                         // enable escaping
        assertEquals("%(msg)", nodeEscaped.toString());

        // --------------------------------------------------------------------
        // 3. Explicitly passing false for escape yields the same result as the
        //    default constructor
        // --------------------------------------------------------------------
        Token falseToken = new Token(0, "msg");
        SimpleKeywordNode nodeExplicitFalse = new SimpleKeywordNode(0, falseToken);
        nodeExplicitFalse.setEscape(false);                  // explicitly disable escaping
        assertEquals("%msg", nodeExplicitFalse.toString());
    }
}
