package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_compile_1_SBTest {

    @Test
    public void testCompile() {
        // Arrange: create a parser with a dummy context and a simple pattern
        Context context = new ContextBase();
        Parser<String> parser = new Parser<>("%custom");
        parser.setContext(context);

        // Parse the pattern to obtain the syntax tree (Node)
        Parser.Node top = parser.parse();

        // Provide a converter map that supplies an IdentityCompositeConverter for "custom"
        Map<String, Supplier<DynamicConverter<String>>> converterMap = new HashMap<>();
        converterMap.put("custom", () -> new IdentityCompositeConverter<>());

        // Act: compile the node tree into a list of converters
        @SuppressWarnings({ "unchecked", "rawtypes" })
        List<Converter<String>> converters = parser.compile(top, (Map) converterMap);

        // The compiled list must contain at least one converter
        assertNotNull("Compiled converters list must not be null", converters);
        assertFalse("Compiled converters list must not be empty", converters.isEmpty());

        // The first (and only) converter should be an IdentityCompositeConverter
        Converter<String> converter = converters.get(0);
        assertTrue("Compiled converter should be an IdentityCompositeConverter",
                converter instanceof IdentityCompositeConverter);

        // Verify that the converter works as expected: it should return the event's toString()
        String testEvent = "TestEvent";
        Object result = converter.convert(testEvent);
        assertEquals("Converter should return the event's toString()", testEvent, result);
    }
}
