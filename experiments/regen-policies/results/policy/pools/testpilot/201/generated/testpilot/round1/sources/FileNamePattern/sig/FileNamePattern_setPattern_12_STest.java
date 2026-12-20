package ch.qos.logback.core.rolling.helper;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_setPattern_12_STest {

    @Test
    public void testSetPattern() {
        // Arrange – create a FileNamePattern with a simple initial pattern
        Context context = new ContextBase();
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}.log", context);

        // The primary converter of the initial pattern must be a DynamicConverter (date token)
        assertTrue("Initial primary converter should be a DynamicConverter",
                fnp.getPrimaryConverter() instanceof DynamicConverter);

        // Act – change the pattern
        String newPattern = "%d{yyyy-MM-dd}.%i.log";
        fnp.setPattern(newPattern);

        // Assert – the stored pattern string is updated
        assertEquals("Pattern string should be updated by setPattern()", newPattern, fnp.getPattern());

        // Assert – the primary converter after the change is still a DynamicConverter
        assertTrue("Primary converter after setPattern should be a DynamicConverter",
                fnp.getPrimaryConverter() instanceof DynamicConverter);
    }
}
