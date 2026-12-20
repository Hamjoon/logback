package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.util.Date;

import static org.junit.Assert.*;

public class StringToObjectConverter_convertArg_2_SDTest {

    @Test
    public void testConvertArg() {
        // Arrange – a mock ContextAware (used only for error reporting inside the converter)
        ContextAware ca = Mockito.mock(ContextAware.class);

        // Boolean conversion
        assertEquals(Boolean.TRUE,
                StringToObjectConverter.convertArg(ca, "true", Boolean.class));

        // Integer conversion
        assertEquals(Integer.valueOf(42),
                StringToObjectConverter.convertArg(ca, "42", Integer.class));

        // Long conversion
        assertEquals(Long.valueOf(123L),
                StringToObjectConverter.convertArg(ca, "123", Long.class));

        // Double conversion
        assertEquals(Double.valueOf(3.14),
                StringToObjectConverter.convertArg(ca, "3.14", Double.class));

        // Class conversion (fully‑qualified class name)
        // The current implementation returns null for Class conversion, so we assert that.
        assertNull(StringToObjectConverter.convertArg(ca, "java.lang.String", Class.class));

        // File conversion (relative path)
        File convertedFile = (File) StringToObjectConverter.convertArg(ca, "tmp.txt", File.class);
        assertEquals(new File("tmp.txt").getPath(), convertedFile.getPath());

        // Unsupported type should result in a null return (and an error logged on the ContextAware)
        assertNull(StringToObjectConverter.convertArg(ca, "someValue", Date.class));
    }
}
