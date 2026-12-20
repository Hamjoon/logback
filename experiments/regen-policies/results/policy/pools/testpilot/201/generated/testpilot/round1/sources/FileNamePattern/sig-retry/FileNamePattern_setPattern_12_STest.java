package ch.qos.logback.core.rolling.helper;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileNamePattern_setPattern_12_STest {

    /**
     * Retrieves the {@code primaryConverter} field from {@link FileNamePattern}
     * via reflection. The field is package‑private in Logback, so we need to
     * make it accessible for the test.
     */
    private static Object getPrimaryConverter(FileNamePattern fnp) throws Exception {
        Field field = FileNamePattern.class.getDeclaredField("primaryConverter");
        field.setAccessible(true);
        return field.get(fnp);
    }

    @Test
    public void testSetPattern() throws Exception {
        // Arrange – create a FileNamePattern with a simple initial pattern
        Context context = new ContextBase();
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}.log", context);

        // The primary converter of the initial pattern must be a DynamicConverter (date token)
        assertTrue("Initial primary converter should be a DynamicConverter",
                getPrimaryConverter(fnp) instanceof DynamicConverter);

        // Act – change the pattern
        String newPattern = "%d{yyyy-MM-dd}.%i.log";
        fnp.setPattern(newPattern);

        // Assert – the stored pattern string is updated
        assertEquals("Pattern string should be updated by setPattern()", newPattern, fnp.getPattern());

        // Assert – the primary converter after the change is still a DynamicConverter
        assertTrue("Primary converter after setPattern should be a DynamicConverter",
                getPrimaryConverter(fnp) instanceof DynamicConverter);
    }
}
