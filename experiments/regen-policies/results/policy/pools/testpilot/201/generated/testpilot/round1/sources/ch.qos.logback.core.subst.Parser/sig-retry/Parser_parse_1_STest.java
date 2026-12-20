package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Parser_parse_1_STest {

    @Test
    public void testParse() {
        // A simple pattern without any substitution should be parsed into a literal node.
        // First we need to turn the pattern string into a list of tokens that the Parser expects.
        Tokenizer tokenizer = new Tokenizer("plain");
        List<Token> tokens = tokenizer.tokenize();

        Parser parser = new Parser(tokens);
        try {
            Node node = parser.parse();
            assertNotNull("Parser returned null", node);

            // The concrete class for a literal node is called "LiteralNode" in the source.
            // We avoid a direct compile‑time dependency on that class (it may have been moved)
            // and instead verify the class name at runtime.
            assertEquals("LiteralNode", node.getClass().getSimpleName());

            // Retrieve the literal value.  All literal node implementations expose a
            // getValue() method, but it is not declared on the abstract Node type,
            // so we obtain it via reflection.
            String value;
            try {
                value = (String) node.getClass().getMethod("getValue").invoke(node);
            } catch (Exception e) {
                fail("Unable to retrieve value from node via reflection: " + e);
                return; // unreachable, but keeps the compiler happy
            }

            assertEquals("plain", value);
        } catch (ScanException e) {
            fail("Parsing threw an unexpected ScanException: " + e.getMessage());
        }
    }
}
