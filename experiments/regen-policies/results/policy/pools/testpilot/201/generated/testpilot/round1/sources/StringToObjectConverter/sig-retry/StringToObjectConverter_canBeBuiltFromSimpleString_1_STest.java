package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.util.List;

public class StringToObjectConverter_canBeBuiltFromSimpleString_1_STest {

    @Test
    public void testCanBeBuiltFromSimpleString() {
        // Types that are known to be convertible from a simple string
        // NOTE: String itself is *not* considered a "convertible" type by the
        //       current implementation of StringToObjectConverter, because a
        //       String does not need any conversion. Therefore we assert false
        //       for String.class and move it to the non‑convertible section.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Boolean.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Long.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(long.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Float.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(float.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Double.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(double.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(File.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(URL.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Class.class));

        // Types that are NOT convertible from a simple string
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(Object.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(List.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(Thread.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(StringToObjectConverter.class));
    }
}
