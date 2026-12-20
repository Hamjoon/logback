package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.net.URL;
import java.util.regex.Pattern;

/**
 * Tests for {@link StringToObjectConverter#convertArg(ContextAware, String, Class)}.
 */
public class StringToObjectConverter_convertArg_2_SDTest {

    @Test
    public void testConvertArg() throws Exception {
        // mock a ContextAware to capture error messages and provide a class loader
        ContextAware ca = Mockito.mock(ContextAware.class);
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(ca.getContext()).thenReturn(ctx);
        Mockito.when(ctx.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());

        // 1. String (no conversion)
        Object s = StringToObjectConverter.convertArg(ca, "hello", String.class);
        assertEquals("hello", s);

        // 2. int primitive (should return Integer)
        Object i = StringToObjectConverter.convertArg(ca, "123", int.class);
        assertEquals(Integer.valueOf(123), i);

        // 3. Boolean wrapper
        Object b = StringToObjectConverter.convertArg(ca, "true", Boolean.class);
        assertEquals(Boolean.TRUE, b);

        // 4. Class conversion
        Object cls = StringToObjectConverter.convertArg(ca, "java.lang.String", Class.class);
        assertEquals(String.class, cls);

        // 5. File conversion
        Object file = StringToObjectConverter.convertArg(ca, "path/to/file", File.class);
        assertEquals(new File("path/to/file"), file);

        // 6. URL conversion
        Object url = StringToObjectConverter.convertArg(ca, "http://example.com", URL.class);
        assertEquals(new URL("http://example.com"), url);

        // 7. Pattern conversion
        Object pattern = StringToObjectConverter.convertArg(ca, "a*b", Pattern.class);
        assertThat(pattern, Matchers.instanceOf(Pattern.class));
        assertEquals(Pattern.compile("a*b").pattern(), ((Pattern) pattern).pattern());

        // 8. Invalid integer conversion – should return null and log an error
        Object badInt = StringToObjectConverter.convertArg(ca, "notanint", int.class);
        assertNull(badInt);
        // verify that an error was reported to the ContextAware
        Mockito.verify(ca, Mockito.atLeastOnce()).addError(Mockito.anyString());
    }
}
