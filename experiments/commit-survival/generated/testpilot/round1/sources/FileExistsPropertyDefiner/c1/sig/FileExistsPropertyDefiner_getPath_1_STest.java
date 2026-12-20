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
import static org.mockito.Mockito.*;

public class FileExistsPropertyDefiner_getPath_1_STest {

    @Test
    public void testGetPath() {
        // Arrange: create the definer and a mocked Context that supplies a property value
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        Context mockContext = mock(Context.class);
        when(mockContext.getProperty("myVar")).thenReturn("resolvedValue");
        definer.setContext(mockContext);

        // The raw path contains a variable placeholder that should be substituted
        String rawPath = "${myVar}/subdir/file.txt";
        definer.setPath(rawPath);

        // Act: invoke the method under test
        String resolvedPath = definer.getPath();

        // Assert: the placeholder should be replaced with the value from the context
        assertEquals("resolvedValue/subdir/file.txt", resolvedPath);
        // Additionally verify that the context was queried exactly once for the variable
        verify(mockContext, times(1)).getProperty("myVar");
    }
}
