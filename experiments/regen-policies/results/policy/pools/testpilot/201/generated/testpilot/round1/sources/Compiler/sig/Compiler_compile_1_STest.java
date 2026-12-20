package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Compiler_compile_1_STest {

    @Test
    public void testCompile() {
        // Arrange: a simple pattern that contains only literal text.
        String pattern = "Hello Logback!";
        Context mockContext = Mockito.mock(Context.class);

        // Act: compile the pattern.
        @SuppressWarnings("unchecked")
        Compiler<Object> compiler = new Compiler<>(pattern, mockContext);
        Converter<Object> head = compiler.compile();

        // Assert: the head of the converter chain must be a LiteralConverter
        // and its literal must match the original pattern string.
        assertNotNull("Compiled converter chain should not be null", head);
        assertTrue("Head converter should be a LiteralConverter",
                head instanceof LiteralConverter);

        @SuppressWarnings("unchecked")
        LiteralConverter<Object> literal = (LiteralConverter<Object>) head;
        assertEquals("LiteralConverter should contain the original pattern text",
                pattern, literal.getLiteral());
    }
}
