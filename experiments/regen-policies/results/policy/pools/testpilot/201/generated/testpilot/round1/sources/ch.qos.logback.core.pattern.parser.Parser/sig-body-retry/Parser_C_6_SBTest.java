package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Parser.Token;
import ch.qos.logback.core.pattern.parser.Parser.IEscapeUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.junit.Assert.*;

public class Parser_C_6_SBTest {

    @Test
    public void testC() throws Exception {
        // -----------------------------------------------------------------
        // 1) SIMPLE_KEYWORD case – should return a SINGLE node
        // -----------------------------------------------------------------
        // Parser expects an IEscapeUtil; we provide a trivial implementation.
        IEscapeUtil dummyEscapeUtil = new IEscapeUtil() {
            @Override
            public String escape(String s) {
                return s; // no escaping needed for the test
            }
        };
        Parser parser = new Parser("", dummyEscapeUtil);

        // obtain the private fields that hold the token list and the current position
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        Field curPosField = Parser.class.getDeclaredField("curPos");
        curPosField.setAccessible(true);

        // -------------------------------------------------
        // SIMPLE_KEYWORD case
        // -------------------------------------------------
        Token simpleToken = new Token(Token.SIMPLE_KEYWORD, "msg");
        tokenListField.set(parser, Collections.singletonList(simpleToken));
        curPosField.setInt(parser, 0);

        Object simpleResult = parser.C();               // invoke the method under test
        assertNotNull("C() should return a non‑null node for SIMPLE_KEYWORD", simpleResult);
        // The concrete class is internal; we verify that it is a Parser.Node
        assertTrue("Result should be a Parser.Node",
                simpleResult instanceof Parser.Node);

        // -------------------------------------------------
        // 2) COMPOSITE_KEYWORD case – should advance the pointer and return a COMPOSITE node
        // -------------------------------------------------
        Token compositeToken = new Token(Token.COMPOSITE_KEYWORD, "replace");
        tokenListField.set(parser, Collections.singletonList(compositeToken));
        curPosField.setInt(parser, 0);

        Object compositeResult = parser.C();            // invoke again for composite case
        assertNotNull("C() should return a non‑null node for COMPOSITE_KEYWORD", compositeResult);
        assertTrue("Result should be a Parser.Node",
                compositeResult instanceof Parser.Node);

        // after processing a COMPOSITE_KEYWORD the parser must have advanced the token pointer
        int curPosAfterComposite = curPosField.getInt(parser);
        assertEquals("Parser should have advanced past the COMPOSITE_KEYWORD token",
                1, curPosAfterComposite);
    }
}
