package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class FileNamePattern_setPattern_12_STest {

    @Test
    public void testSetPattern() throws Exception {
        // Arrange – create a FileNamePattern with a dummy context
        Context context = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("", context);

        // Act – set a complex pattern
        String pattern = "log-%d{yyyy-MM-dd}.%i.txt";
        fileNamePattern.setPattern(pattern);

        // Assert – the pattern string is stored correctly
        assertEquals("Pattern should be stored unchanged", pattern, fileNamePattern.getPattern());

        // Use reflection to locate the internal list of converters (field name may vary across versions)
        Field convertersField = null;
        for (Field f : FileNamePattern.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                convertersField = f;
                break;
            }
        }
        assertNotNull("Could not locate the converters list field via reflection", convertersField);
        convertersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> converters = (List<Object>) convertersField.get(fileNamePattern);

        assertNotNull("Converter list must not be null after setPattern", converters);
        assertFalse("Converter list must contain elements", converters.isEmpty());

        // The first converter should be a LiteralConverter for the static prefix "log-"
        Object firstConverter = converters.get(0);
        assertTrue("First converter should be a LiteralConverter", firstConverter instanceof LiteralConverter);
        Method getLiteral = firstConverter.getClass().getMethod("getLiteral");
        String firstLiteral = (String) getLiteral.invoke(firstConverter);
        assertEquals("First literal should match the static prefix", "log-", firstLiteral);

        // The last converter should be a LiteralConverter for the static suffix ".txt"
        Object lastConverter = converters.get(converters.size() - 1);
        assertTrue("Last converter should be a LiteralConverter", lastConverter instanceof LiteralConverter);
        String lastLiteral = (String) getLiteral.invoke(lastConverter);
        assertEquals("Last literal should match the static suffix", ".txt", lastLiteral);
    }
}
