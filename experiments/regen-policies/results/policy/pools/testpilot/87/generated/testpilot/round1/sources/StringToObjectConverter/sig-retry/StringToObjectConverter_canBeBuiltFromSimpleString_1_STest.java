package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;

import java.io.File;
import java.net.URL;
import java.util.Date;

import static org.junit.Assert.*;

public class StringToObjectConverter_canBeBuiltFromSimpleString_1_STest {

    @Test
    public void testCanBeBuiltFromSimpleString() {
        // Types that the converter knows how to build from a simple string
        Class<?>[] supported = {
                String.class,
                Boolean.class, boolean.class,
                Integer.class, int.class,
                Long.class, long.class,
                Float.class, float.class,
                Double.class, double.class,
                Byte.class, byte.class,
                Short.class, short.class,
                Character.class, char.class,
                URL.class
        };

        for (Class<?> clazz : supported) {
            assertTrue("Expected true for supported type: " + clazz.getName(),
                    StringToObjectConverter.canBeBuiltFromSimpleString(clazz));
        }

        // Types that are *not* supported by the converter
        Class<?>[] unsupported = {
                Object.class,
                Date.class,
                StringBuilder.class,
                Thread.class,
                CoreConstants.class,   // just a constants holder, not convertible
                File.class             // File is not considered a simple‑string convertible type
        };

        for (Class<?> clazz : unsupported) {
            assertFalse("Expected false for unsupported type: " + clazz.getName(),
                    StringToObjectConverter.canBeBuiltFromSimpleString(clazz));
        }
    }
}
