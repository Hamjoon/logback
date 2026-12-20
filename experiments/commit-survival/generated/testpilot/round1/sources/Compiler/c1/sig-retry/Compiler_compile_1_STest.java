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

        // Parse the pattern into a Node tree first (the current Compiler API expects a Node).
        Parser parser = new Parser(pattern);
        Node node = parser.parse();

        // Create the compiler for a generic Object event type using the parsed Node.
        Compiler<Object> compiler = new Compiler<>(node, emptyRuleRegistry);

        // Compile the pattern.
        Converter<Object> head = compiler.compile();

        // The head of the chain must be a LiteralConverter.
        assertNotNull("Compiled converter chain should not be null", head);
        assertTrue("Head of the chain should be a LiteralConverter",
                head instanceof LiteralConverter);

        // Verify that the literal stored in the converter matches the pattern.
        LiteralConverter literalConverter = (LiteralConverter) head;
        // LiteralConverter in recent Logback versions provides getLiteral().
        // If it does not, fall back to reflection (still compiles).
        String literal;
        try {
            literal = literalConverter.getLiteral();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Use reflection as a safety net for older versions.
            try {
                java.lang.reflect.Field f = literalConverter.getClass().getDeclaredField("literal");
                f.setAccessible(true);
                literal = (String) f.get(literalConverter);
            } catch (Exception ex) {
                throw new AssertionError("Unable to retrieve literal from LiteralConverter", ex);
            }
        }
        assertEquals("LiteralConverter should contain the original pattern text",
                pattern, literal);

        // There should be no further converters in the chain for a pure‑literal pattern.
        assertNull("LiteralConverter should be the only element in the chain", literalConverter.getNext());
    }
}
