package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileNamePattern_parse_1_SBTest {

    @Test
    public void testParse() throws Exception {
        // Arrange: a pattern that contains a right parenthesis which must be escaped internally
        String pattern = "log-%d{yyyy-MM-dd}.%i).log";

        // Use a mock Context – the real implementation is not needed for this unit test
        Context mockContext = Mockito.mock(Context.class);

        // FileNamePattern has a constructor (String pattern, Context context)
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);

        // Act: invoke the parse method (the method under test)
        fileNamePattern.parse();

        // Assert 1: the original pattern string is preserved (no escaped version leaked out)
        Field patternField = FileNamePattern.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String storedPattern = (String) patternField.get(fileNamePattern);
        assertEquals("The original pattern should be preserved after parsing", pattern, storedPattern);

        // Assert 2: the internal headTokenConverter is created (i.e., parsing succeeded)
        Field headTokenConverterField = FileNamePattern.class.getDeclaredField("headTokenConverter");
        headTokenConverterField.setAccessible(true);
        Object headTokenConverter = headTokenConverterField.get(fileNamePattern);
        assertNotNull("headTokenConverter should be non‑null after successful parse", headTokenConverter);

        // Optional sanity check: the converter chain should contain at least one LiteralConverter
        // (the pattern starts with a literal "log-")
        String headClassName = headTokenConverter.getClass().getSimpleName();
        assertTrue("The head of the converter chain should be a LiteralConverter or CompositeConverter",
                headClassName.contains("Literal") || headClassName.contains("Composite"));
    }
}
