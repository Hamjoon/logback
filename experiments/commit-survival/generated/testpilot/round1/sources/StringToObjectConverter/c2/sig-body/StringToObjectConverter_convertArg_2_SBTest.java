package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.Charset;

/**
 * Tests for {@link StringToObjectConverter#convertArg(ContextAware, String, Class)}.
 * All assertions are performed inside a single @Test method as required.
 */
public class StringToObjectConverter_convertArg_2_SBTest {

    // Simple enum for enum conversion testing
    private enum TestEnum {
        ONE, TWO
    }

    // Class that follows the "valueOf(String)" convention
    public static class MyValueOfClass {
        private final String value;

        private MyValueOfClass(String value) {
            this.value = value;
        }

        public static MyValueOfClass valueOf(String s) {
            return new MyValueOfClass(s);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof MyValueOfClass)) return false;
            MyValueOfClass other = (MyValueOfClass) obj;
            return value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "MyValueOfClass[" + value + "]";
        }
    }

    @Test
    public void testConvertArg() {
        // Mock ContextAware – the converter does not use it for the tested branches,
        // but a non‑null instance is required by the method signature.
        ContextAware ca = Mockito.mock(ContextAware.class);

        // 1. String conversion (trims whitespace)
        assertEquals("hello", StringToObjectConverter.convertArg(ca, "  hello  ", String.class));

        // 2. Primitive numeric conversions
        assertEquals(Integer.valueOf(42), StringToObjectConverter.convertArg(ca, " 42 ", int.class));
        assertEquals(Long.valueOf(123L), StringToObjectConverter.convertArg(ca, " 123 ", long.class));
        assertEquals(Float.valueOf(3.14f), StringToObjectConverter.convertArg(ca, " 3.14 ", float.class));
        assertEquals(Double.valueOf(2.718), StringToObjectConverter.convertArg(ca, " 2.718 ", double.class));

        // 3. Boolean conversion (case‑insensitive)
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "TrUe", boolean.class));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "false", boolean.class));

        // 4. Enum conversion
        assertEquals(TestEnum.ONE, StringToObjectConverter.convertArg(ca, "ONE", TestEnum.class));

        // 5. Conversion via static valueOf(String) method
        MyValueOfClass expectedValueOf = new MyValueOfClass("abc");
        assertEquals(expectedValueOf, StringToObjectConverter.convertArg(ca, "abc", MyValueOfClass.class));

        // 6. Charset conversion
        Charset utf8 = Charset.forName("UTF-8");
        assertEquals(utf8, StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class));

        // 7. Null input should yield null irrespective of target type
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
        assertNull(StringToObjectConverter.convertArg(ca, null, int.class));
    }
}
