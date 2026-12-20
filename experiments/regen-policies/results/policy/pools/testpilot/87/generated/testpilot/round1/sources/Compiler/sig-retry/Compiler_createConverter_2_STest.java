package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link Compiler#createConverter(ch.qos.logback.core.pattern.parser.SimpleKeywordNode)}.
 */
public class Compiler_createConverter_2_STest {

    @Test
    public void testCreateConverter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a Compiler instance.
        //    The current Logback version requires a root Node and a rule‑registry
        //    map in the constructor.  We supply a dummy root node (a simple
        //    keyword node) and an empty map – the compiler does not use the
        //    root for the createConverter tests.
        // --------------------------------------------------------------------
        SimpleKeywordNode dummyRoot = new SimpleKeywordNode(
                ParserConstants.KEYWORD,          // token type for a keyword
                "root",                           // dummy name
                new ArrayList<String>());        // no options

        Map<String, String> emptyRuleRegistry = new HashMap<>();

        Compiler<Object> compiler = new Compiler<Object>(dummyRoot, emptyRuleRegistry) {
            // No additional behaviour required for the test.
        };

        // --------------------------------------------------------------------
        // 2. Unknown keyword – should yield a LiteralConverter containing the
        //    original keyword text.
        // --------------------------------------------------------------------
        SimpleKeywordNode unknownNode = new SimpleKeywordNode(
                ParserConstants.KEYWORD,
                "unknownKeyword",
                new ArrayList<String>());

        Converter unknownConv = compiler.createConverter(unknownNode);
        assertTrue("Converter for an unknown keyword must be a LiteralConverter",
                unknownConv instanceof LiteralConverter);

        // The literal field in LiteralConverter is private; obtain it via reflection.
        Field literalField = LiteralConverter.class.getDeclaredField("literal");
        literalField.setAccessible(true);
        String literalValue = (String) literalField.get(unknownConv);
        assertEquals("unknownKeyword", literalValue);

        // --------------------------------------------------------------------
        // 3. Known keyword – e.g. \"msg\" – should yield a DynamicConverter
        //    (MessageConverter) that formats the logging event message.
        // --------------------------------------------------------------------
        SimpleKeywordNode msgNode = new SimpleKeywordNode(
                ParserConstants.KEYWORD,
                "msg",
                new ArrayList<String>());

        Converter msgConv = compiler.createConverter(msgNode);
        assertTrue("Converter for the known keyword 'msg' must be a DynamicConverter",
                msgConv instanceof DynamicConverter);

        // The concrete class name for the message converter contains the word
        // \"Message\" (e.g., MessageConverter). This assertion is tolerant to
        // package‑specific naming while still confirming the correct type.
        assertThat(msgConv.getClass().getSimpleName(),
                Matchers.containsString("Message"));
    }
}
