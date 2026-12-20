package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SDTest {

    @Test
    public void testWrite() {
        // ----- case 1: convert returns a non‑null string -----
        Converter<Object> nonNullConverter = new Converter<Object>() {
            @Override
            protected String convert(Object event) {
                return "converted";
            }
        };
        StringBuilder sb1 = new StringBuilder();
        nonNullConverter.write(sb1, new Object());
        assertEquals("converted", sb1.toString());

        // ----- case 2: convert returns null (nothing should be appended) -----
        Converter<Object> nullConverter = new Converter<Object>() {
            @Override
            protected String convert(Object event) {
                return null;
            }
        };
        StringBuilder sb2 = new StringBuilder("prefix");
        nullConverter.write(sb2, new Object());
        assertEquals("prefix", sb2.toString());
    }
}
