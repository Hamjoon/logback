package ch.qos.logback.core.pattern.parser;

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

import java.lang.reflect.Method;

/**
 * Test class for the {@code Parser#Eopt()} method.
 */
public class Parser_Eopt_4_STest {

    @Test
    public void testEopt() throws Exception {
        // Pattern containing an option (the part inside curly braces)
        String pattern = "%d{HH:mm:ss}";

        // Create a parser for the pattern
        Parser parser = new Parser(pattern);

        // The method Eopt() is package‑private, so we obtain it via reflection
        Method eoptMethod = Parser.class.getDeclaredMethod("Eopt");
        eoptMethod.setAccessible(true);

        // Invoke the method. It should return a non‑null Node representing the option.
        Object nodeObj = eoptMethod.invoke(parser);
        assertNotNull("Eopt() should return a non‑null node", nodeObj);
        assertTrue("Returned object should be an instance of Parser.Node",
                nodeObj instanceof Parser.Node);

        // The Node's textual representation should contain the option string.
        // We use reflection to obtain the 'text' field if it exists; otherwise we fall back to toString().
        String nodeText;
        try {
            java.lang.reflect.Field textField = nodeObj.getClass().getDeclaredField("text");
            textField.setAccessible(true);
            Object txt = textField.get(nodeObj);
            nodeText = txt != null ? txt.toString() : "";
        } catch (NoSuchFieldException nsfe) {
            // If the field does not exist, use toString()
            nodeText = nodeObj.toString();
        }

        // Verify that the option "HH:mm:ss" is present in the node's text.
        assertThat("Node text should contain the option string",
                nodeText, Matchers.containsString("HH:mm:ss"));
    }
}
