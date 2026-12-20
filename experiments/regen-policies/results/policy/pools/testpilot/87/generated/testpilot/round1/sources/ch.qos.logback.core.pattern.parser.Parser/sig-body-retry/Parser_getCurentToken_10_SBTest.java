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
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_getCurentToken_10_SBTest {

    @Test
    public void testGetCurentToken() throws Exception {
        // Create a Parser instance – the pattern string is irrelevant for this test.
        Parser parser = new Parser("");

        // Obtain the (private) Token class via reflection.
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.pattern.parser.Parser$Token");

        // Prepare a mock Token instance.
        Object mockToken = Mockito.mock(tokenClass);

        // Build a token list containing the mock token (raw List to avoid compile‑time visibility issues).
        @SuppressWarnings("unchecked")
        List<Object> tokenList = new ArrayList<>();
        tokenList.add(mockToken);

        // Use reflection to inject the token list and manipulate the pointer.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // Case 1: pointer points to a valid token.
        pointerField.setInt(parser, 0);
        Object result = parser.getCurentToken(); // return type is Parser.Token, but we treat it as Object
        assertNotNull("Token should be returned when pointer < tokenList.size()", result);
        assertSame("Returned token must be the one stored at the current pointer", mockToken, result);

        // Case 2: pointer is beyond the last token.
        pointerField.setInt(parser, tokenList.size()); // pointer == 1
        assertNull("Token should be null when pointer >= tokenList.size()", parser.getCurentToken());
    }
}
