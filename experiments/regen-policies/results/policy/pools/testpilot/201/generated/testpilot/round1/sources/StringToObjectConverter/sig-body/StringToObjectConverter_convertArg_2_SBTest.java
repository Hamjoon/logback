package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class StringToObjectConverter_convertArg_2_SBTest {

    // Simple enum for testing enum conversion
    private enum TestEnum {
        ONE, TWO
    }

    // Class that follows the "valueOf(String)" convention
    private static class MyValue {
        private final String value;

        private MyValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        // The method that StringToObjectConverter will invoke via reflection
        public static MyValue valueOf(String s) {
            return new MyValue(s);
        }
    }

    @Test
    public void testConvertArg() {
        // Mock ContextAware – it is not used by the current conversion logic,
        // but the method signature requires it.
        ContextAware ca = Mockito.mock(ContextAware.class);

        // 1. null value returns null
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));

        // 2. String conversion (trims whitespace)
        assertEquals("hello", StringToObjectConverter.convertArg(ca, "  hello  ", String.class));

        // 3. Primitive numeric conversions
        assertEquals(Integer.valueOf(42), StringToObjectConverter.convertArg(ca, " 42 ", int.class));
        assertEquals(Long.valueOf(123L), StringToObjectConverter.convertArg(ca, "123", long.class));
        assertEquals(Float.valueOf(3.14f), StringToObjectConverter.convertArg(ca, "3.14", float.class));
        assertEquals(Double.valueOf(2.718), StringToObjectConverter.convertArg(ca, "2.718", double.class));

        // 4. Boolean conversion (case‑insensitive)
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "TrUe", boolean.class));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "false", boolean.class));

        // 5. Enum conversion
        assertEquals(TestEnum.ONE, StringToObjectConverter.convertArg(ca, "ONE", TestEnum.class));

        // 6. Conversion via a static valueOf(String) method
        MyValue mv = (MyValue) StringToObjectConverter.convertArg(ca, "test", MyValue.class);
        assertNotNull(mv);
        assertEquals("test", mv.getValue());

        // 7. Charset conversion
        Charset cs = (Charset) StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), cs);
    }
}
