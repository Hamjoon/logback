package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Parser#peekAtCurentToken()}.
 */
public class Parser_peekAtCurentToken_5_SBTest {

    @Test
    public void testPeekAtCurentToken() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Create a Parser instance.
        //    The public constructor of {@link Parser} expects a List<Token>,
        //    not a String, so we pass an empty list – it will be replaced later
        //    via reflection.
        // -----------------------------------------------------------------
        Parser parser = new Parser(new ArrayList<>());

        // -----------------------------------------------------------------
        // 2️⃣  Obtain the (package‑private) inner class {@code Parser.Token}
        //    via reflection because it is not visible to the test code.
        // -----------------------------------------------------------------
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.subst.Parser$Token");
        Constructor<?> tokenCtor = tokenClass.getDeclaredConstructor(int.class, String.class);
        tokenCtor.setAccessible(true);

        // -----------------------------------------------------------------
        // 3️⃣  Build a token list with two distinct tokens.
        // -----------------------------------------------------------------
        Object tokenA = tokenCtor.newInstance(0, "first");
        Object tokenB = tokenCtor.newInstance(1, "second");
        List<Object> tokenList = new ArrayList<>();
        tokenList.add(tokenA);
        tokenList.add(tokenB);

        // -----------------------------------------------------------------
        // 4️⃣  Inject the token list and the pointer into the parser via
        //    reflection (both fields are package‑private).
        // -----------------------------------------------------------------
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // ---- Scenario 1: pointer points to the first token ----
        pointerField.setInt(parser, 0);
        Object result1 = parser.peekAtCurentToken();
        assertSame("When pointer < tokenList.size(), the token at the pointer must be returned",
                tokenA, result1);

        // ---- Scenario 2: pointer points to the second token ----
        pointerField.setInt(parser, 1);
        Object result2 = parser.peekAtCurentToken();
        assertSame("When pointer < tokenList.size(), the token at the pointer must be returned",
                tokenB, result2);

        // ---- Scenario 3: pointer is past the end of the list ----
        pointerField.setInt(parser, tokenList.size()); // 2 in this case
        Object result3 = parser.peekAtCurentToken();
        assertNull("When pointer >= tokenList.size(), null must be returned", result3);
    }
}
