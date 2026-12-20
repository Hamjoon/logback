package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

public class FileExistsPropertyDefiner_setPath_2_STest {

    @Test
    public void testSetPath() throws Exception {
        // Arrange: create a mock Context that will resolve a variable
        Context mockContext = mock(Context.class);
        when(mockContext.getProperty("myVar")).thenReturn("resolvedValue");

        // Create the definer and inject the mock context
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setContext(mockContext);

        // Act 1: set a path containing a variable placeholder
        String pathWithVar = "${myVar}/subdir/file.txt";
        definer.setPath(pathWithVar);

        // Use reflection to read the private 'path' field
        Field pathField = FileExistsPropertyDefiner.class.getDeclaredField("path");
        pathField.setAccessible(true);
        String actualPath = (String) pathField.get(definer);

        // Assert that the variable was substituted correctly
        assertEquals("resolvedValue/subdir/file.txt", actualPath);

        // Act 2: set a plain path without any variable
        String plainPath = "/absolute/path/to/file.log";
        definer.setPath(plainPath);
        String actualPlainPath = (String) pathField.get(definer);

        // Assert that the plain path is stored unchanged
        assertEquals(plainPath, actualPlainPath);
    }
}
