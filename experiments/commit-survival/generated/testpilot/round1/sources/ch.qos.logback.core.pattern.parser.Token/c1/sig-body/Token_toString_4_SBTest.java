package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_4_SBTest {

    @Test
    public void testToString() {
        // All token types defined in the enum
        Token.Type[] types = Token.Type.values();

        // Expected textual representation for each type as used in Token.toString()
        String[] expectedTypeStrings = new String[types.length];
        for (int i = 0; i < types.length; i++) {
            switch (types[i]) {
                case PERCENT:
                    expectedTypeStrings[i] = "%";
                    break;
                case FORMAT_MODIFIER:
                    expectedTypeStrings[i] = "FormatModifier";
                    break;
                case LITERAL:
                    expectedTypeStrings[i] = "LITERAL";
                    break;
                case OPTION:
                    expectedTypeStrings[i] = "OPTION";
                    break;
                case SIMPLE_KEYWORD:
                    expectedTypeStrings[i] = "SIMPLE_KEYWORD";
                    break;
                case COMPOSITE_KEYWORD:
                    expectedTypeStrings[i] = "COMPOSITE_KEYWORD";
                    break;
                case RIGHT_PARENTHESIS:
                    expectedTypeStrings[i] = "RIGHT_PARENTHESIS";
                    break;
                default:
                    expectedTypeStrings[i] = "UNKNOWN";
            }
        }

        // Verify both the null‑value and non‑null‑value forms of toString()
        for (int i = 0; i < types.length; i++) {
            // Token with a null value
            Token tokenNull = new Token(types[i]);
            String expectedNull = "Token(" + expectedTypeStrings[i] + ")";
            assertEquals(expectedNull, tokenNull.toString());

            // Token with a non‑null value
            Token tokenVal = new Token(types[i], "val");
            String expectedVal = "Token(" + expectedTypeStrings[i] + ", \"val\")";
            assertEquals(expectedVal, tokenVal.toString());
        }
    }
}
