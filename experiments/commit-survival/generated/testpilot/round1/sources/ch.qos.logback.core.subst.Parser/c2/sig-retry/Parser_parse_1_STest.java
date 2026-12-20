package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_parse_1_STest {

    @Test
    public void testParse() throws ScanException {
        // Arrange: a simple pattern without any substitution tokens
        String pattern = "Hello, Logback!";

        // Act: parse the pattern using the static parse method
        Node node = Parser.parse(pattern);

        // Assert: the result must not be null and its string representation
        // should be exactly the original pattern (i.e., a literal node)
        assertNotNull("Parsed node should not be null", node);
        assertEquals("Node should represent the original pattern", pattern, node.toString());
    }
}
