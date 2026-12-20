// Use this package and copy the imports your test needs.
package ch.qos.logback.core.subst;

// ch.qos.logback.core.subst.Parser
// void advanceTokenPointer()
import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class Parser_advanceTokenPointer_2_STest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Initialise a Parser with a simple literal string.
        Parser parser = new Parser("sample");

        // Access the private 'tokenPointer' field via reflection.
        Field tokenPointerField = Parser.class.getDeclaredField("tokenPointer");
        tokenPointerField.setAccessible(true);

        // Capture the value before advancing.
        int before = (int) tokenPointerField.get(parser);

        // Invoke the method under test.
        parser.advanceTokenPointer();

        // Capture the value after advancing.
        int after = (int) tokenPointerField.get(parser);

        // Verify that the pointer has moved forward by exactly one position.
        assertEquals("Token pointer should increment by one after advanceTokenPointer()", before + 1, after);
    }
}
