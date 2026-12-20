package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.parser.TokenStream;
import ch.qos.logback.core.pattern.parser.TokenStream.TokenizerState;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_emitOptionToken_2_SBTest {

    @Test
    public void testEmitOptionToken() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a TokenStream whose internal state we can manipulate.
        // -----------------------------------------------------------------
        // The real TokenStream does not have a no‑arg constructor; it expects a
        // pattern string (the pattern is irrelevant for this test).
        TokenStream tokenStream = new TokenStream("");

        // Force the stream into OPTION_STATE so that emitOptionToken will reset it.
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        stateField.set(tokenStream, TokenizerState.OPTION_STATE);

        // -----------------------------------------------------------------
        // 2. Create an OptionTokenizer instance via reflection (no public ctor).
        // -----------------------------------------------------------------
        OptionTokenizer tokenizer = (OptionTokenizer)
                OptionTokenizer.class.getDeclaredConstructor().newInstance();

        // Inject the prepared TokenStream (the field is package‑private).
        Field tsField = OptionTokenizer.class.getDeclaredField("tokenStream");
        tsField.setAccessible(true);
        tsField.set(tokenizer, tokenStream);

        // -----------------------------------------------------------------
        // 3. Prepare arguments for the package‑private emitOptionToken method.
        // -----------------------------------------------------------------
        List<Object> tokenList = new ArrayList<>();               // will receive Token objects
        List<String> optionList = Arrays.asList("firstOption", "secondOption");

        Method emitMethod = OptionTokenizer.class
                .getDeclaredMethod("emitOptionToken", List.class, List.class);
        emitMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        emitMethod.invoke(tokenizer, tokenList, optionList);

        // -----------------------------------------------------------------
        // 5. Assertions.
        // -----------------------------------------------------------------
        // 5.1 Exactly one token must have been emitted.
        assertEquals("Exactly one token should be emitted", 1, tokenList.size());

        // 5.2 The emitted token must be of type OPTION and hold the original list.
        Object emitted = tokenList.get(0);
        Class<?> tokenClass = emitted.getClass(); // TokenStream.Token (package‑private)

        // ---- token.type -------------------------------------------------
        Field typeField = tokenClass.getDeclaredField("type");
        typeField.setAccessible(true);
        Object typeValue = typeField.get(emitted); // enum constant

        // The enum type is TokenStream.Token.Type (package‑private).  Retrieve the
        // OPTION constant via reflection.
        Class<?> typeEnumClass = typeValue.getClass();
        Object optionEnum = Enum.valueOf((Class<Enum>) typeEnumClass, "OPTION");

        assertEquals("Token type must be OPTION", optionEnum, typeValue);

        // ---- token.value ------------------------------------------------
        Field valueField = tokenClass.getDeclaredField("value");
        valueField.setAccessible(true);
        Object value = valueField.get(emitted);

        assertSame("Token value must be the same option list instance", optionList, value);

        // 5.3 The token stream state must have been reset to LITERAL_STATE.
        Object finalState = stateField.get(tokenStream);
        assertEquals("Token stream state must be LITERAL_STATE after emission",
                TokenizerState.LITERAL_STATE, finalState);
    }
}
