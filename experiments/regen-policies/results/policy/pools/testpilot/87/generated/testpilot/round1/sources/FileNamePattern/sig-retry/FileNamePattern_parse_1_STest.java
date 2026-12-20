package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests the {@link FileNamePattern#parse()} method.
 */
public class FileNamePattern_parse_1_STest {

    @Test
    public void testParse() throws Exception {
        // Arrange: a pattern containing a date token followed by a literal suffix
        Context ctx = new ContextBase();
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.log", ctx);
        fnp.setContext(ctx);

        // Act: invoke the private parsing logic
        fnp.parse();

        // Assert: the internal converter chain must start with a DateConverter
        // and be followed by a LiteralConverter containing ".log".
        Field headField = FileNamePattern.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headObj = headField.get(fnp);
        assertNotNull("Head converter should not be null after parsing", headObj);
        assertThat("Head converter should be a DateConverter",
                headObj.getClass().getName(),
                Matchers.endsWith("DateConverter"));

        @SuppressWarnings("unchecked")
        Converter<Object> headConv = (Converter<Object>) headObj;
        Converter<Object> nextConv = headConv.getNext();
        assertNotNull("There should be a next converter after the DateConverter", nextConv);
        assertThat("Next converter should be a LiteralConverter",
                nextConv.getClass().getName(),
                Matchers.endsWith("LiteralConverter"));

        // Verify the literal value using reflection (LiteralConverter may not expose getLiteral())
        LiteralConverter literalConv = (LiteralConverter) nextConv;
        Field literalField = LiteralConverter.class.getDeclaredField("literal");
        literalField.setAccessible(true);
        String literal = (String) literalField.get(literalConv);
        assertEquals("Literal part of the pattern should be \".log\"",
                ".log", literal);
    }
}
