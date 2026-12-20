package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringToObjectConverter#convertArg(ContextAware, String, Class)}.
 * The test covers successful conversions for several common target types and
 * verifies that an error is logged and {@code null} is returned for an invalid
 * conversion.
 */
public class StringToObjectConverter_convertArg_2_STest {

    @Test
    public void testConvertArg() {
        // Arrange
        ContextAware ca = Mockito.mock(ContextAware.class);

        // 1. Integer conversion (wrapper and primitive)
        Object intObj = StringToObjectConverter.convertArg(ca, "42", Integer.class);
        assertEquals(Integer.valueOf(42), intObj);
        Object intPrim = StringToObjectConverter.convertArg(ca, "7", int.class);
        assertEquals(Integer.valueOf(7), intPrim); // primitive int is boxed to Integer

        // 2. Boolean conversion (wrapper and primitive)
        Object boolObj = StringToObjectConverter.convertArg(ca, "true", Boolean.class);
        assertEquals(Boolean.TRUE, boolObj);
        Object boolPrim = StringToObjectConverter.convertArg(ca, "false", boolean.class);
        assertEquals(Boolean.FALSE, boolPrim); // primitive boolean is boxed to Boolean

        // 3. Class conversion
        Object classObj = StringToObjectConverter.convertArg(ca, "java.lang.String", Class.class);
        assertEquals(String.class, classObj);

        // 4. String conversion (should return the original string)
        String original = "some text";
        Object stringObj = StringToObjectConverter.convertArg(ca, original, String.class);
        assertSame(original, stringObj);

        // 5. Null handling – the literal "null" (case‑insensitive) should yield null
        Object nullObj = StringToObjectConverter.convertArg(ca, CoreConstants.NULL, Object.class);
        assertNull(nullObj);
        Object nullObjMixedCase = StringToObjectConverter.convertArg(ca, "NuLl", Object.class);
        assertNull(nullObjMixedCase);

        // 6. Invalid conversion – non‑numeric string to Integer should log an error and return null
        Object invalid = StringToObjectConverter.convertArg(ca, "notANumber", Integer.class);
        assertNull(invalid);
        // Verify that an error was reported to the ContextAware mock
        Mockito.verify(ca, Mockito.atLeastOnce()).addError(Mockito.anyString());

        // 7. Verify that no unexpected interactions occurred beyond the error logging above
        Mockito.verifyNoMoreInteractions(ca);
    }
}
