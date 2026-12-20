package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class StringToObjectConverter_convertArg_2_SBDTest {

    // simple enum for testing enum conversion
    private enum TestEnum {
        FOO, BAR
    }

    // class that follows the "valueOf(String)" convention
    public static class MyValue {
        private final String value;

        private MyValue(String value) {
            this.value = value;
        }

        public static MyValue valueOf(String s) {
            return new MyValue(s);
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testConvertArg() {
        ContextAware ca = Mockito.mock(ContextAware.class);

        // null value returns null
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));

        // String conversion (trims)
        assertEquals("hello", StringToObjectConverter.convertArg(ca, "  hello  ", String.class));

        // primitive numeric conversions
        assertEquals(Integer.valueOf(42), StringToObjectConverter.convertArg(ca, "42", int.class));
        assertEquals(Long.valueOf(1234567890123L), StringToObjectConverter.convertArg(ca, "1234567890123", long.class));
        assertEquals(Float.valueOf(3.14f), StringToObjectConverter.convertArg(ca, "3.14", float.class));
        assertEquals(Double.valueOf(2.71828), StringToObjectConverter.convertArg(ca, "2.71828", double.class));

        // boolean conversion (case‑insensitive)
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "TrUe", boolean.class));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "false", boolean.class));

        // enum conversion (exact name required)
        assertEquals(TestEnum.FOO, StringToObjectConverter.convertArg(ca, "FOO", TestEnum.class));

        // conversion via static valueOf(String) method
        MyValue mv = (MyValue) StringToObjectConverter.convertArg(ca, "test", MyValue.class);
        assertNotNull(mv);
        assertEquals("test", mv.getValue());

        // Charset conversion
        Charset cs = (Charset) StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), cs);
    }
}
