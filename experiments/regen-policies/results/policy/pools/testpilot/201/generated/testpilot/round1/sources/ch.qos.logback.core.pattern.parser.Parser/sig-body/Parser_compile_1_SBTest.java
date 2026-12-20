package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_compile_1_SBTest {

    @Test
    public void testCompile() {
        // Arrange: create a parser with a dummy context
        Parser parser = new Parser();
        parser.setContext(new ContextAwareBase());

        // Build a simple pattern that uses a custom conversion word "custom"
        Parser.Node top = parser.parse("%custom");

        // Provide a converter map that supplies an IdentityCompositeConverter for "custom"
        Map<String, Supplier<DynamicConverter>> converterMap = new HashMap<>();
        converterMap.put("custom", () -> new IdentityCompositeConverter<>());

        // Act: compile the node tree into a converter chain
        @SuppressWarnings({ "unchecked", "rawtypes" })
        Converter<Object> converter = parser.compile(top, (Map) converterMap);

        // Assert: the resulting converter should be an IdentityCompositeConverter
        assertNotNull("Compiled converter must not be null", converter);
        assertTrue("Compiled converter should be an IdentityCompositeConverter",
                converter instanceof IdentityCompositeConverter);

        // Verify that the converter works as expected: it should return the event's toString()
        String testEvent = "TestEvent";
        Object result = converter.convert(testEvent);
        assertEquals("Converter should return the event's toString()", testEvent, result);
    }
}
