package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_tokenize_1_STest {

    @Test
    public void testTokenize() throws Exception {
        // a simple pattern containing a literal, a message converter and a newline converter
        String pattern = "Hello %msg%n";

        // TokenStream needs an escape util – RegularEscapeUtil works for the default case
        TokenStream tokenStream = new TokenStream(pattern, new RegularEscapeUtil());

        // invoke the method under test – we deliberately use a wildcard type to avoid
        // compile‑time coupling to the (possibly non‑public) Token class
        List<?> tokens = tokenStream.tokenize();

        // we expect three tokens: literal, %msg converter, %n converter
        assertEquals("Unexpected number of tokens", 3, tokens.size());

        // helper methods to read token fields via reflection
        Method getType = null;
        Method getValue = null;

        // -----------------------------------------------------------------
        // first token – literal text
        // -----------------------------------------------------------------
        Object t0 = tokens.get(0);
        getType = t0.getClass().getMethod("getType");
        getValue = t0.getClass().getMethod("getValue");
        Object type0 = getType.invoke(t0);
        Object value0 = getValue.invoke(t0);
        // the enum's toString() yields its name (e.g. LITERAL)
        assertEquals("First token should be a literal", "LITERAL", type0.toString());
        assertEquals("Literal value is wrong", "Hello ", value0);

        // -----------------------------------------------------------------
        // second token – %msg converter
        // -----------------------------------------------------------------
        Object t1 = tokens.get(1);
        Object type1 = getType.invoke(t1);
        Object value1 = getValue.invoke(t1);
        assertEquals("Second token should be a converter", "CONVERTER", type1.toString());
        assertEquals("Converter value is wrong", "%msg", value1);

        // -----------------------------------------------------------------
        // third token – %n (newline) converter
        // -----------------------------------------------------------------
        Object t2 = tokens.get(2);
        Object type2 = getType.invoke(t2);
        Object value2 = getValue.invoke(t2);
        assertEquals("Third token should be a converter", "CONVERTER", type2.toString());
        assertEquals("Converter value is wrong", "%n", value2);
    }
}
