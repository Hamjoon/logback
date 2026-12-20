package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModelHandler_extractStem_4_SBTest {

    @Test
    public void testExtractStem() {
        // ImportModelHandler requires a Context; ContextBase is a concrete implementation.
        ImportModelHandler handler = new ImportModelHandler(new ContextBase());

        // null input should return null
        assertNull("null input", handler.extractStem(null));

        // class name without a dot should return null
        assertNull("no dot", handler.extractStem("MyClass"));

        // class name ending with a dot should return null
        assertNull("dot at end", handler.extractStem("com.example."));

        // normal fully‑qualified class name
        assertEquals("simple name extraction", "MyClass",
                handler.extractStem("com.example.MyClass"));

        // nested class name (multiple dots)
        assertEquals("nested class extraction", "Inner",
                handler.extractStem("org.example.Outer.Inner"));

        // leading dot (edge case) – should return the part after the dot
        assertEquals("leading dot", "MyClass",
                handler.extractStem(".MyClass"));
    }
}
