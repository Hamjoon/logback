package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Parser_getCurentToken_10_STest {

    /**
     * Helper that invokes a private/protected method on {@link Parser} via reflection.
     */
    private static Object invoke(Parser parser, String methodName) throws Exception {
        Method m = Parser.class.getDeclaredMethod(methodName);
        m.setAccessible(true);
        return m.invoke(parser);
    }

    @Test
    public void testGetCurentToken() throws Exception {
        // pattern contains a converter (%msg) and a literal newline (%n)
        Parser parser = new Parser("%msg%n", new RegularEscapeUtil());

        // before any token is read the current token must be null
        assertNull("Current token should be null before parsing starts",
                invoke(parser, "getCurentToken"));

        // read first token
        Object firstToken = invoke(parser, "nextToken");
        assertNotNull("First token must not be null", firstToken);
        assertSame("Current token must be the first token just read",
                firstToken, invoke(parser, "getCurentToken"));

        // read second token
        Object secondToken = invoke(parser, "nextToken");
        assertNotNull("Second token must not be null", secondToken);
        assertSame("Current token must be the second token just read",
                secondToken, invoke(parser, "getCurentToken"));

        // read the EOF token (or null, depending on implementation)
        Object eofToken = invoke(parser, "nextToken");
        // Some implementations return null at EOF; we accept both null or a token object.
        // In either case, after the final read the current token should match what was returned.
        assertSame("Current token must be the token returned after the last read",
                eofToken, invoke(parser, "getCurentToken"));
    }
}
