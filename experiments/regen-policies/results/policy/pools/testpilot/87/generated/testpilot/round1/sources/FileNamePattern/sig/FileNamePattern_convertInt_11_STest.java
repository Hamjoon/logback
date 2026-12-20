package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_convertInt_11_STest {

    @Test
    public void testConvertInt() throws Exception {
        // Pattern with explicit width – should be zero‑padded to the given length
        FileNamePattern patternWithWidth = new FileNamePattern("log-%i{3}.log");
        assertEquals("007", patternWithWidth.convertInt(7));
        assertEquals("123", patternWithWidth.convertInt(123)); // no truncation, just normal conversion

        // Pattern without explicit width – should return the plain integer string
        FileNamePattern patternNoWidth = new FileNamePattern("log-%i.log");
        assertEquals("5", patternNoWidth.convertInt(5));
        assertEquals("42", patternNoWidth.convertInt(42));
    }
}
