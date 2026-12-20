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
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link Parser#COMPOSITE(String)}.
 */
public class Parser_COMPOSITE_8_STest {

    @Test
    public void testCOMPOSITE() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a Parser with a mocked Context
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        // The Parser constructor expects (String pattern, Context context)
        Parser parser = new Parser("", mockContext);

        // ------------------------------------------------------------
        // Act – request a known composite converter ("replace")
        // ------------------------------------------------------------
        Parser.Node replaceNode = parser.COMPOSITE("replace");

        // ------------------------------------------------------------
        // Assert – the node should contain a ReplacingCompositeConverter
        // ------------------------------------------------------------
        Field converterField = replaceNode.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        Object converter = converterField.get(replaceNode);
        assertTrue("Converter should be a ReplacingCompositeConverter",
                converter instanceof ReplacingCompositeConverter);

        // ------------------------------------------------------------
        // Act & Assert – an unknown keyword must raise ScanException
        // ------------------------------------------------------------
        try {
            parser.COMPOSITE("unknownCompositeKeyword");
            fail("Expected ScanException for an unknown composite keyword");
        } catch (ScanException e) {
            // Verify that the exception message mentions the unknown keyword
            assertThat(e.getMessage(), Matchers.containsString("unknownCompositeKeyword"));
        }
    }
}
