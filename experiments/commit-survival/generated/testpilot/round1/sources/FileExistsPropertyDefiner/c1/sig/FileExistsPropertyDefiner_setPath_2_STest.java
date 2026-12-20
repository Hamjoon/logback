package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class FileExistsPropertyDefiner_setPath_2_STest {

    @Test
    public void testSetPath() throws Exception {
        // Arrange: mock a Context that resolves a variable
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("myVar")).thenReturn("resolved");

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setContext(mockContext);

        // Act: set a path containing a variable placeholder
        definer.setPath("${myVar}/test.txt");

        // Use reflection to read the private 'path' field set by setPath
        Field pathField = FileExistsPropertyDefiner.class.getDeclaredField("path");
        pathField.setAccessible(true);
        String actualPath = (String) pathField.get(definer);

        // Assert: the placeholder should be substituted with the value from the context
        assertEquals("resolved/test.txt", actualPath);
    }
}
