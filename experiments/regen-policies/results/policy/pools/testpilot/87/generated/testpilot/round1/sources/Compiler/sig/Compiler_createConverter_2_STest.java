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

/**
 * Tests for {@link Compiler#createConverter(ch.qos.logback.core.pattern.parser.SimpleKeywordNode)}.
 */
public class Compiler_createConverter_2_STest {

    @Test
    public void testCreateConverter() {
        // Compiler is not abstract in the current Logback version, but to be safe we
        // instantiate it via an anonymous subclass.
        Compiler compiler = new Compiler() {
            // No additional behaviour required for the test.
        };

        // --------------------------------------------------------------------
        // 1. Unknown keyword – should yield a LiteralConverter containing the
        //    original keyword text.
        // --------------------------------------------------------------------
        SimpleKeywordNode unknownNode = new SimpleKeywordNode("unknownKeyword", new ArrayList<String>());
        Converter unknownConv = compiler.createConverter(unknownNode);
        assertTrue("Converter for an unknown keyword must be a LiteralConverter",
                unknownConv instanceof LiteralConverter);
        // The literal stored by LiteralConverter is the raw keyword.
        assertEquals("unknownKeyword", ((LiteralConverter) unknownConv).getLiteral());

        // --------------------------------------------------------------------
        // 2. Known keyword – e.g. \"msg\" – should yield a DynamicConverter
        //    (MessageConverter) that formats the logging event message.
        // --------------------------------------------------------------------
        SimpleKeywordNode msgNode = new SimpleKeywordNode("msg", new ArrayList<String>());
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
