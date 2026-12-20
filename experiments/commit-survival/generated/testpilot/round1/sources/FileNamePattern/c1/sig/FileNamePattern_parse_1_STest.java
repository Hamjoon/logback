package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.PatternProcessor;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileNamePattern_parse_1_STest {

    @Test
    public void testParse() throws ScanException {
        // Arrange: create a FileNamePattern with a simple pattern that contains a literal and a date token
        String pattern = "test-%d{yyyy-MM-dd}.log";
        Context context = new ContextBase(); // a minimal Context implementation
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Act: invoke the parse method
        fileNamePattern.parse();

        // Assert: the internal PatternProcessor must be created
        PatternProcessor processor = fileNamePattern.getPatternProcessor();
        assertNotNull("PatternProcessor should not be null after parsing", processor);

        // The first converter in the processor should be a LiteralConverter with the literal "test-"
        Converter<?> head = processor.getHeadConverter();
        assertNotNull("Head converter should not be null", head);
        assertThat(head, instanceOf(LiteralConverter.class));

        LiteralConverter literalConverter = (LiteralConverter) head;
        assertEquals("The literal part of the pattern should be 'test-'", "test-", literalConverter.getLiteral());

        // Additionally, verify that the pattern is recognised as a date pattern
        assertTrue("FileNamePattern should recognise a date token in the pattern", fileNamePattern.isDatePattern());
    }
}
