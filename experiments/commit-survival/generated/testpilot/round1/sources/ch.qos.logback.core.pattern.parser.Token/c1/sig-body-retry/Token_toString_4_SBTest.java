package ch.qos.logback.core.pattern.parser;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Token_toString_4_SBTest {

    @Test
    public void testToString() throws Exception {
        /* -------------------------------------------------------------
         *  Obtain the inner enum that represents the token type.
         *  The original source defines it as Token.Type, but some
         *  versions of Logback expose it differently (e.g. as a
         *  private enum).  Using reflection makes the test robust
         *  against those variations.
         * ------------------------------------------------------------- */
        Class<?> tokenClass = Token.class;
        Class<?> typeEnum = null;
        for (Class<?> inner : tokenClass.getDeclaredClasses()) {
            if (inner.getSimpleName().equals("Type") && inner.isEnum()) {
                typeEnum = inner;
                break;
            }
        }
        assertNotNull("Token.Type enum could not be found via reflection", typeEnum);

        Object[] enumConstants = typeEnum.getEnumConstants();
        assertTrue("Token.Type enum should contain at least one constant", enumConstants.length > 0);

        /* -------------------------------------------------------------
         *  Build a map that translates each enum constant name to the
         *  textual representation used by Token.toString().
         *  The original test expects a special string for PERCENT and
         *  a capital‑ized form for FORMAT_MODIFIER.
         * ------------------------------------------------------------- */
        Map<String, String> nameToString = new HashMap<>();
        for (Object constant : enumConstants) {
            String enumName = ((Enum<?>) constant).name();
            switch (enumName) {
                case "PERCENT":
                    nameToString.put(enumName, "%");
                    break;
                case "FORMAT_MODIFIER":
                    nameToString.put(enumName, "FormatModifier");
                    break;
                default:
                    nameToString.put(enumName, enumName);
            }
        }

        /* -------------------------------------------------------------
         *  Prepare constructors for the two Token variants:
         *   1) Token(Type)
         *   2) Token(Type, String)
         * ------------------------------------------------------------- */
        Constructor<Token> ctorNoValue = Token.class.getConstructor(typeEnum);
        Constructor<Token> ctorWithValue = Token.class.getConstructor(typeEnum, String.class);

        /* -------------------------------------------------------------
         *  Verify the string representation for each token type,
         *  both when the value is null and when it is a non‑null string.
         * ------------------------------------------------------------- */
        for (Object constant : enumConstants) {
            String enumName = ((Enum<?>) constant).name();
            String typeString = nameToString.get(enumName);

            // Token with a null value
            Token tokenNull = ctorNoValue.newInstance(constant);
            String expectedNull = "Token(" + typeString + ")";
            assertEquals(expectedNull, tokenNull.toString());

            // Token with a non‑null value
            Token tokenVal = ctorWithValue.newInstance(constant, "val");
            String expectedVal = "Token(" + typeString + ", \"val\")";
            assertEquals(expectedVal, tokenVal.toString());
        }
    }
}
