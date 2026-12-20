package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compiler_compile_1_STest {

    @Test
    public void testCompile() {
        // A pattern consisting only of literal text – no conversion words.
        String pattern = "Hello Logback";

        // The rule registry can be empty because the pattern does not contain any
        // conversion words that need to be looked up.
        Map<String, String> emptyRuleRegistry = Collections.emptyMap();

        // Create the compiler for a generic Object event type.
        Compiler<Object> compiler = new Compiler<>(pattern, emptyRuleRegistry);

        // Compile the pattern.
        Converter<Object> head = compiler.compile();

        // The head of the chain must be a LiteralConverter.
        assertNotNull("Compiled converter chain should not be null", head);
        assertTrue("Head of the chain should be a LiteralConverter",
                head instanceof LiteralConverter);

        // Verify that the literal stored in the converter matches the pattern.
        LiteralConverter literalConverter = (LiteralConverter) head;
        assertEquals("LiteralConverter should contain the original pattern text",
                pattern, literalConverter.getLiteral());

        // There should be no further converters in the chain for a pure‑literal pattern.
        assertNull("LiteralConverter should be the only element in the chain", literalConverter.getNext());
    }
}
