package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.math.BigDecimal;
import java.net.URL;
import java.util.Date;
import java.util.List;

/**
 * Tests for {@link StringToObjectConverter#canBeBuiltFromSimpleString(Class)}.
 */
public class StringToObjectConverter_canBeBuiltFromSimpleString_1_STest {

    @Test
    public void testCanBeBuiltFromSimpleString() {
        // Types that the converter knows how to build from a simple string
        Class<?>[] convertible = {
                String.class,
                Boolean.class, boolean.class,
                Integer.class, int.class,
                Long.class, long.class,
                Float.class, float.class,
                Double.class, double.class,
                Byte.class, byte.class,
                Short.class, short.class,
                Character.class, char.class,
                // Types with a public constructor that accepts a single String argument
                File.class,
                URL.class,
                BigDecimal.class,
                Date.class
        };

        for (Class<?> clazz : convertible) {
            assertTrue("Expected " + clazz.getName() + " to be convertible from a simple string",
                    StringToObjectConverter.canBeBuiltFromSimpleString(clazz));
        }

        // Types that are *not* convertible from a simple string
        Class<?>[] nonConvertible = {
                Object.class,
                List.class
        };

        for (Class<?> clazz : nonConvertible) {
            assertFalse("Expected " + clazz.getName() + " NOT to be convertible from a simple string",
                    StringToObjectConverter.canBeBuiltFromSimpleString(clazz));
        }
    }
}
