package ch.qos.logback.core.subst;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests the {@code peekAtCurentToken()} method of {@link Parser}.
 * The method should return the token at the current pointer when the pointer
 * is within the token list and {@code null} when the pointer is past the end.
 *
 * This test uses reflection because {@code Parser.Token} is a non‑public
 * inner class and the {@code Parser} constructor in the version under test
 * expects a {@code List<Token>} rather than a pattern {@code String}.
 */
public class Parser_peekAtCurentToken_5_SBTest {

    @Test
    public void testPeekAtCurentToken() throws Exception {
        // --------------------------------------------------------------------
        // 1) Create a Parser instance.
        //    The available constructor takes a List<Token>.  We create an empty
        //    list and instantiate via reflection.
        // --------------------------------------------------------------------
        Constructor<?> ctor;
        try {
            ctor = Parser.class.getDeclaredConstructor(List.class);
        } catch (NoSuchMethodException e) {
            // fallback to a no‑arg constructor if the signature changed again
            ctor = Parser.class.getDeclaredConstructor();
        }
        ctor.setAccessible(true);
        Parser parser = (Parser) ctor.newInstance(new ArrayList<>());

        // --------------------------------------------------------------------
        // 2) Prepare a token list containing a single mocked Token.
        //    Token is a private inner class, so we obtain its Class object
        //    via reflection and create a mock of that type.
        // --------------------------------------------------------------------
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.subst.Parser$Token");
        Object mockToken = Mockito.mock(tokenClass);

        @SuppressWarnings("unchecked")
        List<Object> tokenList = new ArrayList<>();
        tokenList.add(mockToken);

        // Inject the token list into the parser.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        // --------------------------------------------------------------------
        // 3) Scenario 1 – pointer points to a valid token (index 0).
        // --------------------------------------------------------------------
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, 0);

        Method peekMethod = Parser.class.getDeclaredMethod("peekAtCurentToken");
        peekMethod.setAccessible(true);
        Object result = peekMethod.invoke(parser);

        assertSame(
                "When pointer is within bounds, the token at that position must be returned",
                mockToken,
                result
        );

        // --------------------------------------------------------------------
        // 4) Scenario 2 – pointer is past the end of the list (index == size).
        // --------------------------------------------------------------------
        pointerField.setInt(parser, tokenList.size()); // i.e., 1

        result = peekMethod.invoke(parser);
        assertNull(
                "When pointer is beyond the token list, null must be returned",
                result
        );
    }
}
