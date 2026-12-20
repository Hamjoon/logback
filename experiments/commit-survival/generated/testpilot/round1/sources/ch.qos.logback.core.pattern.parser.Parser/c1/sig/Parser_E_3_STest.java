package ch.qos.logback.core.pattern.parser;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test class for {@link Parser#E()}.
 */
public class Parser_E_3_STest {

    @Test
    public void testE() throws Exception {
        // Arrange: a simple pattern containing a single conversion word
        Parser parser = new Parser("%msg");

        // Act: invoke the method under test
        Parser.Node node = parser.E();

        // Assert: the node must be non‑null and of the expected internal type
        assertNotNull("E() should return a non‑null node", node);
        // The concrete class name for a conversion specifier node ends with "ConverterNode"
        assertTrue("Node should be a ConverterNode",
                node.getClass().getSimpleName().endsWith("ConverterNode"));

        // Use reflection to verify that the parsed converter name is exactly "msg"
        Field converterNameField = node.getClass().getDeclaredField("converterName");
        converterNameField.setAccessible(true);
        String converterName = (String) converterNameField.get(node);
        assertEquals("Converter name parsed by E() should be 'msg'", "msg", converterName);
    }
}
