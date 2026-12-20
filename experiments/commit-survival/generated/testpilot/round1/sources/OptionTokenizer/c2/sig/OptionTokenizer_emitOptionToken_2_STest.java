package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.parser.TokenStream.Token;
import ch.qos.logback.core.pattern.parser.TokenStream.Token.Type;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionTokenizer_emitOptionToken_2_STest {

    @Test
    public void testEmitOptionToken() throws Exception {
        // -----------------------------------------------------------------
        // Prepare an OptionTokenizer instance whose internal buffer contains
        // the option text "myOption".  The private fields that the method
        // relies on are set via reflection – this mirrors the state the
        // tokenizer would be in after having parsed an option.
        // -----------------------------------------------------------------
        OptionTokenizer tokenizer = new OptionTokenizer();

        // The OptionTokenizer keeps the characters it has read in a
        // StringBuilder called "sb".  It also tracks the start and end
        // positions of the current option with the fields "start" and "end".
        // These names are the ones used in the Logback source (as of 1.2.x).
        Field sbField = OptionTokenizer.class.getDeclaredField("sb");
        sbField.setAccessible(true);
        StringBuilder sb = new StringBuilder("myOption");
        sbField.set(tokenizer, sb);

        Field startField = OptionTokenizer.class.getDeclaredField("start");
        startField.setAccessible(true);
        startField.setInt(tokenizer, 0);

        Field endField = OptionTokenizer.class.getDeclaredField("end");
        endField.setAccessible(true);
        endField.setInt(tokenizer, sb.length());

        // -----------------------------------------------------------------
        // Prepare the collections that will receive the emitted token and
        // the extracted option string.
        // -----------------------------------------------------------------
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = new ArrayList<>();

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        tokenizer.emitOptionToken(tokenList, optionList);

        // -----------------------------------------------------------------
        // Verify that a single OPTION token has been added to tokenList.
        // -----------------------------------------------------------------
        assertEquals("Exactly one token should be emitted", 1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals("The token type must be OPTION", Type.OPTION, token.getType());
        assertEquals("The token value must match the option text", "myOption", token.getValue());

        // -----------------------------------------------------------------
        // Verify that the option string has been added to optionList.
        // -----------------------------------------------------------------
        assertEquals("Option list must contain exactly one entry", 1, optionList.size());
        assertEquals("Option list entry must be the same as the token value", "myOption", optionList.get(0));

        // -----------------------------------------------------------------
        // Verify that the tokenizer's internal state has been cleared.
        // -----------------------------------------------------------------
        StringBuilder sbAfter = (StringBuilder) sbField.get(tokenizer);
        assertEquals("StringBuilder should be cleared after emission", 0, sbAfter.length());
        assertEquals("Start index should be reset to 0", 0, startField.getInt(tokenizer));
        assertEquals("End index should be reset to 0", 0, endField.getInt(tokenizer));
    }
}
