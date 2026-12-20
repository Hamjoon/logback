package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Fixed test that creates {@link Token} instances via reflection so it does not
 * depend on the visibility or exact name of the {@code Token.Type} enum.
 */
public class Token_toString_4_SBTest {

    /**
     * Creates a {@link Token} instance using reflection.
     *
     * @param typeName the name of the enum constant (e.g. "PERCENT")
     * @param value    the token value, or {@code null} if the token has no value
     * @return a new {@link Token}
     * @throws Exception if reflection fails
     */
    private Token createToken(String typeName, String value) throws Exception {
        // Load the inner enum class Token$Type
        Class<?> typeEnum = Class.forName("ch.qos.logback.core.pattern.parser.Token$Type");
        // Resolve the requested enum constant
        Object enumConstant = Enum.valueOf((Class<Enum>) typeEnum, typeName);
        // Choose the appropriate constructor (with or without a value)
        Constructor<Token> ctor;
        if (value == null) {
            ctor = Token.class.getConstructor(typeEnum);
            return ctor.newInstance(enumConstant);
        } else {
            ctor = Token.class.getConstructor(typeEnum, String.class);
            return ctor.newInstance(enumConstant, value);
        }
    }

    @Test
    public void testToString() throws Exception {
        // Token with a null value – should omit the value part.
        Token percentToken = createToken("PERCENT", null);
        assertEquals("Token(%)", percentToken.toString());

        // Token with a non‑null value – should include the quoted value.
        Token literalToken = createToken("LITERAL", "abc");
        assertEquals("Token(LITERAL, \"abc\")", literalToken.toString());

        // Another non‑null case for a different type.
        Token optionToken = createToken("OPTION", "myOption");
        assertEquals("Token(OPTION, \"myOption\")", optionToken.toString());

        // Ensure the FORMAT_MODIFIER type works as expected with null value.
        Token formatModToken = createToken("FORMAT_MODIFIER", null);
        assertEquals("Token(FormatModifier)", formatModToken.toString());

        // Composite keyword with a value.
        Token compositeToken = createToken("COMPOSITE_KEYWORD", "comp");
        assertEquals("Token(COMPOSITE_KEYWORD, \"comp\")", compositeToken.toString());
    }
}
