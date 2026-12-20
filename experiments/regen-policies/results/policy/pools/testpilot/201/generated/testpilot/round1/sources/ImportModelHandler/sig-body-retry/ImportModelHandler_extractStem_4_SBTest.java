package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImportModelHandler_extractStem_4_SBTest {

    @Test
    public void testExtractStem() {
        // ImportModelHandler requires a Context; ContextBase is a simple concrete implementation.
        ImportModelHandler handler = new ImportModelHandler(new ContextBase());

        // null input should return null
        assertNull("extractStem(null) should return null", handler.extractStem(null));

        // No dot in the string should return null
        assertNull("extractStem(\"MyClass\") should return null", handler.extractStem("MyClass"));

        // Dot at the end should return null
        assertNull("extractStem(\"com.example.\") should return null", handler.extractStem("com.example."));

        // Normal fully‑qualified class name
        assertEquals("String", handler.extractStem("java.lang.String"));
        assertEquals("Outer$Inner", handler.extractStem("com.example.Outer$Inner"));

        // Multiple dots, ensure the last segment is returned
        assertEquals("Leaf", handler.extractStem("a.b.c.d.Leaf"));
    }
}
