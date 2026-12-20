package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Fixed test for {@link FileNamePattern}.
 *
 * <p>
 * The original test relied on internal Logback classes (e.g. {@code PatternProcessor})
 * and on package‑private methods that are no longer available in recent Logback
 * releases.  This version uses reflection to reach the same internal state without
 * depending on those removed APIs, keeping the original intent of the test
 * (verifying that a literal part and a date token are correctly parsed).
 * </p>
 */
public class FileNamePattern_parse_1_STest {

    @Test
    public void testParse() throws Exception {
        // Arrange: create a FileNamePattern with a simple pattern that contains a literal and a date token
        String pattern = "test-%d{yyyy-MM-dd}.log";
        Context context = new ContextBase();               // a minimal Context implementation
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Act: invoke the parse method (this populates the internal pattern processor)
        fileNamePattern.parse();

        // -----------------------------------------------------------------
        // 1) Verify that the internal pattern processor has been created.
        // -----------------------------------------------------------------
        // The field name in FileNamePattern is "patternProcessor".  It is
        // private, so we obtain it via reflection.
        Field ppField = FileNamePattern.class.getDeclaredField("patternProcessor");
        ppField.setAccessible(true);
        Object patternProcessor = ppField.get(fileNamePattern);
        assertNotNull("PatternProcessor should not be null after parsing", patternProcessor);

        // -----------------------------------------------------------------
        // 2) Verify that the first converter is a LiteralConverter with the
        //    literal "test-".
        // -----------------------------------------------------------------
        // The PatternProcessor (whatever its concrete class) exposes a
        // method called "getHeadConverter()" that returns the first
        // Converter in the chain.
        Method getHeadConverter = patternProcessor.getClass()
                .getMethod("getHeadConverter");
        Object headConverter = getHeadConverter.invoke(patternProcessor);
        assertNotNull("Head converter should not be null", headConverter);
        assertThat(headConverter, instanceOf(LiteralConverter.class));

        // Extract the literal value from the LiteralConverter.  The field
        // is called "literal" and is private.
        Field literalField = LiteralConverter.class.getDeclaredField("literal");
        literalField.setAccessible(true);
        String literal = (String) literalField.get(headConverter);
        assertEquals("The literal part of the pattern should be 'test-'", "test-", literal);

        // -----------------------------------------------------------------
        // 3) Verify that the pattern is recognised as containing a date token.
        // -----------------------------------------------------------------
        // Newer Logback versions expose a public method isDateInPattern().
        // If it does not exist we fall back to the private boolean field
        // "dateInPattern".
        boolean hasDateToken;
        try {
            Method isDateInPattern = FileNamePattern.class.getMethod("isDateInPattern");
            hasDateToken = (Boolean) isDateInPattern.invoke(fileNamePattern);
        } catch (NoSuchMethodException e) {
            // fallback to private field
            Field dateField = FileNamePattern.class.getDeclaredField("dateInPattern");
            dateField.setAccessible(true);
            hasDateToken = (Boolean) dateField.get(fileNamePattern);
        }
        assertTrue("FileNamePattern should recognise a date token in the pattern", hasDateToken);
    }
}
