package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringToObjectConverter#convertArg(ContextAware, String, Class)}.
 * The test covers conversion of primitive wrapper types and {@link Class} objects.
 */
public class StringToObjectConverter_convertArg_2_STest {

    @Test
    public void testConvertArg() {
        // Arrange – a mock ContextAware that returns a Context with a proper ClassLoader
        ContextAware ca = Mockito.mock(ContextAware.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(ca.getContext()).thenReturn(context);
        Mockito.when(context.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());

        // 1. Boolean conversion
        Object boolResult = StringToObjectConverter.convertArg(ca, "true", Boolean.class);
        assertTrue("Expected Boolean conversion to yield Boolean.TRUE", Boolean.TRUE.equals(boolResult));

        // 2. Integer conversion
        Object intResult = StringToObjectConverter.convertArg(ca, "123", Integer.class);
        assertEquals("Expected Integer conversion to yield 123", Integer.valueOf(123), intResult);

        // 3. Long conversion (using primitive type)
        Object longResult = StringToObjectConverter.convertArg(ca, "456789", long.class);
        assertEquals("Expected long conversion to yield 456789L", Long.valueOf(456789L), longResult);

        // 4. Double conversion
        Object doubleResult = StringToObjectConverter.convertArg(ca, "3.1415", Double.class);
        assertEquals("Expected Double conversion to yield 3.1415", Double.valueOf(3.1415), doubleResult);

        // 5. Class conversion – fully‑qualified class name
        Object classResult = StringToObjectConverter.convertArg(ca, "java.lang.String", Class.class);
        assertSame("Expected Class conversion to yield String.class", String.class, classResult);

        // 6. String conversion (no conversion needed)
        Object stringResult = StringToObjectConverter.convertArg(ca, "some text", String.class);
        assertEquals("Expected String conversion to return the original string", "some text", stringResult);
    }
}
