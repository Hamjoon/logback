package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collections;
import static org.junit.Assert.*;

public class Parser_C_6_SBTest {

    @Test
    public void testC() throws Exception {
        // create a Parser instance – the pattern itself is irrelevant because we will
        // replace the internal token list via reflection.
        Parser parser = new Parser("", new ContextAwareBase() {});

        // obtain the private fields that hold the token list and the current position
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        Field curPosField = Parser.class.getDeclaredField("curPos");
        curPosField.setAccessible(true);

        // -------------------------------------------------
        // 1) SIMPLE_KEYWORD case – should return a SINGLE node
        // -------------------------------------------------
        Token simpleToken = new Token(Token.SIMPLE_KEYWORD, "msg");
        tokenListField.set(parser, Collections.singletonList(simpleToken));
        curPosField.setInt(parser, 0);

        Object simpleResult = parser.C();               // invoke the method under test
        assertNotNull("C() should return a non‑null node for SIMPLE_KEYWORD", simpleResult);
        // the exact concrete class is internal; we only verify that it is a FormattingNode
        assertTrue("Result should be a FormattingNode",
                simpleResult instanceof Parser.FormattingNode);

        // -------------------------------------------------
        // 2) COMPOSITE_KEYWORD case – should advance the pointer and return a COMPOSITE node
        // -------------------------------------------------
        Token compositeToken = new Token(Token.COMPOSITE_KEYWORD, "replace");
        tokenListField.set(parser, Collections.singletonList(compositeToken));
        curPosField.setInt(parser, 0);

        Object compositeResult = parser.C();            // invoke again for composite case
        assertNotNull("C() should return a non‑null node for COMPOSITE_KEYWORD", compositeResult);
        assertTrue("Result should be a FormattingNode",
                compositeResult instanceof Parser.FormattingNode);

        // after processing a COMPOSITE_KEYWORD the parser must have advanced the token pointer
        int curPosAfterComposite = curPosField.getInt(parser);
        assertEquals("Parser should have advanced past the COMPOSITE_KEYWORD token",
                1, curPosAfterComposite);
    }
}
