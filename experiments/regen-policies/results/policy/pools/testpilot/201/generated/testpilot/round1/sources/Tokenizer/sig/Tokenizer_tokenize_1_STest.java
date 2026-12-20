package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Tokenizer_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // Input containing a literal part, a start token, a variable name and an end token,
        // followed by another literal part.
        String pattern = "abc${var}def";

        Tokenizer tokenizer = new Tokenizer(pattern);
        List<Tokenizer.Token> tokens = tokenizer.tokenize();

        // Expected token sequence:
        // 0 : LITERAL  "abc"
        // 1 : START    "${"
        // 2 : LITERAL  "var"
        // 3 : END      "}"
        // 4 : LITERAL  "def"
        assertEquals("Unexpected number of tokens", 5, tokens.size());

        // token 0 – leading literal
        Tokenizer.Token t0 = tokens.get(0);
        assertEquals(Tokenizer.Token.Type.LITERAL, t0.type);
        assertEquals("abc", t0.value);

        // token 1 – start of a substitution
        Tokenizer.Token t1 = tokens.get(1);
        assertEquals(Tokenizer.Token.Type.START, t1.type);
        assertEquals("${", t1.value);

        // token 2 – the variable name
        Tokenizer.Token t2 = tokens.get(2);
        assertEquals(Tokenizer.Token.Type.LITERAL, t2.type);
        assertEquals("var", t2.value);

        // token 3 – end of a substitution
        Tokenizer.Token t3 = tokens.get(3);
        assertEquals(Tokenizer.Token.Type.END, t3.type);
        assertEquals("}", t3.value);

        // token 4 – trailing literal
        Tokenizer.Token t4 = tokens.get(4);
        assertEquals(Tokenizer.Token.Type.LITERAL, t4.type);
        assertEquals("def", t4.value);
    }
}
