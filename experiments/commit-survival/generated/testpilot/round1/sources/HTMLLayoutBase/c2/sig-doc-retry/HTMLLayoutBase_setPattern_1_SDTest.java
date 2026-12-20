package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setPattern_1_SDTest {

    @Test
    public void testSetPattern() throws Exception {
        // Use a concrete subclass of PatternLayoutBase (PatternLayout) which is
        // available in the logback core library.
        PatternLayout layout = new PatternLayout();

        // A mock Context is sufficient for start()
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Define a simple pattern and invoke the method under test
        String pattern = "%msg%n";
        layout.setPattern(pattern);
        layout.start(); // compilation of the pattern happens on start()

        // ---- Verify that the pattern string was stored correctly ----
        // The field "pattern" is declared in PatternLayoutBase (the direct superclass)
        Field patternField = layout.getClass().getSuperclass().getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertEquals("Pattern field should contain the value passed to setPattern",
                pattern, patternField.get(layout));

        // ---- Verify that the pattern was compiled into converters ----
        // The compiled list is stored in the protected field "instanceConverterList"
        Field listField = layout.getClass().getSuperclass().getDeclaredField("instanceConverterList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Converter<?>> converters = (List<Converter<?>>) listField.get(layout);

        assertNotNull("Converter list must not be null after start()", converters);
        assertFalse("Converter list must contain at least one element", converters.isEmpty());

        // The first converter for the pattern "%msg%n" should be a MessageConverter
        String firstConverterName = converters.get(0).getClass().getSimpleName().toLowerCase();
        assertTrue("First converter should be a message converter",
                firstConverterName.contains("message"));
    }
}
