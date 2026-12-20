package ch.qos.logback.core.subst;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_peekAtCurentToken_5_SBTest {

    @Test
    public void testPeekAtCurentToken() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a Parser instance.
        //    The only public constructor in this version of Logback expects a
        //    List<Token>.  We can safely pass an empty raw list because we will
        //    replace the internal list later via reflection.
        // -----------------------------------------------------------------
        Parser parser = new Parser(new ArrayList<>());

        // -----------------------------------------------------------------
        // 2. Obtain the (non‑public) Token class via reflection.
        // -----------------------------------------------------------------
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.subst.Parser$Token");

        // -----------------------------------------------------------------
        // 3. Create two distinct token instances (they do not need any state
        //    for this test – we only compare object identity).
        // -----------------------------------------------------------------
        Object firstToken = tokenClass.getDeclaredConstructor().newInstance();
        Object secondToken = tokenClass.getDeclaredConstructor().newInstance();

        // -----------------------------------------------------------------
        // 4. Build a raw token list and inject it into the parser.
        // -----------------------------------------------------------------
        List<Object> tokenList = new ArrayList<>();
        tokenList.add(firstToken);
        tokenList.add(secondToken);

        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        // -----------------------------------------------------------------
        // 5. Obtain the 'pointer' field (int) and manipulate it.
        // -----------------------------------------------------------------
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // -----------------------------------------------------------------
        // 6. Helper to invoke the private/ package‑private method
        //    peekAtCurentToken() via reflection.
        // -----------------------------------------------------------------
        Method peekMethod = Parser.class.getDeclaredMethod("peekAtCurentToken");
        peekMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // Case 1: pointer points inside the list – should return the token at
        //         the current position.
        // -----------------------------------------------------------------
        pointerField.setInt(parser, 0);
        Object tokenAtZero = peekMethod.invoke(parser);
        assertSame(
                "When pointer < tokenList.size(), peekAtCurentToken should return the token at pointer",
                firstToken,
                tokenAtZero
        );

        // -----------------------------------------------------------------
        // Case 2: pointer is exactly at the end of the list – should return null.
        // -----------------------------------------------------------------
        pointerField.setInt(parser, tokenList.size());
        Object tokenAtEnd = peekMethod.invoke(parser);
        assertNull(
                "When pointer >= tokenList.size(), peekAtCurentToken should return null",
                tokenAtEnd
        );
    }
}
