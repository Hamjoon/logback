package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringToObjectConverter#convertArg(ContextAware, String, Class)}.
 */
public class StringToObjectConverter_convertArg_2_SDTest {

    @Test
    public void testConvertArg() {
        // Arrange – create a ContextAware that can supply a proper ClassLoader
        ContextAware ca = Mockito.mock(ContextAware.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(ca.getContext()).thenReturn(context);
        Mockito.when(context.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());

        // Act & Assert – conversion to Integer
        Object intResult = StringToObjectConverter.convertArg(ca, "42", Integer.class);
        assertEquals(Integer.valueOf(42), intResult);

        // Act & Assert – conversion to Boolean
        Object boolResult = StringToObjectConverter.convertArg(ca, "true", Boolean.class);
        assertEquals(Boolean.TRUE, boolResult);

        // Act & Assert – conversion to Class
        Object classResult = StringToObjectConverter.convertArg(ca, "java.lang.String", Class.class);
        assertEquals(String.class, classResult);

        // Act & Assert – unsupported type should return null and log an error
        Object unsupportedResult = StringToObjectConverter.convertArg(ca, "not-a-number", Double.class);
        assertNull(unsupportedResult);
        // Verify that an error was reported to the ContextAware instance
        Mockito.verify(ca, Mockito.atLeastOnce()).addError(Mockito.anyString());
    }
}
