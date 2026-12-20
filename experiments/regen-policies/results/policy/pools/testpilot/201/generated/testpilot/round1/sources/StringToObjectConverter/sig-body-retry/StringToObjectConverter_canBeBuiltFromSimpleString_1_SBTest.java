package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.nio.charset.Charset;
import java.util.ArrayList;

/**
 * Tests for {@link StringToObjectConverter#canBeBuiltFromSimpleString(Class)}.
 */
public class StringToObjectConverter_canBeBuiltFromSimpleString_1_SBTest {

    // Simple enum for testing enum handling
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testCanBeBuiltFromSimpleString() {
        // primitive types – according to the current implementation they are NOT
        // considered “simple strings”, so the method should return false.
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));

        // java.lang classes – should be true
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));

        // classes that follow the valueOf(String) convention – should be true
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(BigInteger.class));

        // enum types – should be true
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(SampleEnum.class));

        // Charset – should be true
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));

        // a class that does NOT satisfy any of the above – should be false
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(ArrayList.class));
    }
}
