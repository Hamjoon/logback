package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.Charset;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringToObjectConverter_convertArg_2_SBDTest {

    // Simple enum for testing enum conversion
    enum MyEnum {
        FOO, BAR
    }

    // Class with a public static valueOf(String) method for testing the valueOf convention
    static class MyValueOf {
        private final String value;

        private MyValueOf(String value) {
            this.value = value;
        }

        public static MyValueOf valueOf(String s) {
            return new MyValueOf(s);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyValueOf)) return false;
            MyValueOf that = (MyValueOf) o;
            return value.equals(that.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "MyValueOf{" + "value='" + value + '\'' + '}';
        }
    }

    @Test
    public void testConvertArg() {
        ContextAware ca = Mockito.mock(ContextAware.class);

        // null value returns null
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));

        // String trimming
        assertEquals("hello", StringToObjectConverter.convertArg(ca, "  hello  ", String.class));

        // Primitive numeric types
        assertEquals(42, StringToObjectConverter.convertArg(ca, "42", int.class));
        assertEquals(1234567890123L, StringToObjectConverter.convertArg(ca, "1234567890123", long.class));
        assertEquals(3.14f, StringToObjectConverter.convertArg(ca, "3.14", float.class));
        assertEquals(2.718, StringToObjectConverter.convertArg(ca, "2.718", double.class));

        // Boolean (case‑insensitive)
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "TRUE", boolean.class));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "false", boolean.class));

        // Enum conversion
        assertEquals(MyEnum.FOO, StringToObjectConverter.convertArg(ca, "FOO", MyEnum.class));

        // ValueOf convention
        MyValueOf expectedValueOf = MyValueOf.valueOf("test");
        assertEquals(expectedValueOf, StringToObjectConverter.convertArg(ca, "test", MyValueOf.class));

        // Charset conversion
        Charset utf8 = Charset.forName("UTF-8");
        assertEquals(utf8, StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class));

        // Unsupported type returns null
        assertNull(StringToObjectConverter.convertArg(ca, "anything", Object.class));
    }
}
