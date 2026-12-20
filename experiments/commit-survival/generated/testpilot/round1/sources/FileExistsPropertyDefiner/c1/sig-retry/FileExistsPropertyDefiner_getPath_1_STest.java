package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FileExistsPropertyDefiner_getPath_1_STest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * The {@code getPath()} method of {@link FileExistsPropertyDefiner} does **not**
     * perform variable substitution – it simply returns the raw value that was set
     * via {@code setPath()}. This test verifies that behaviour.
     */
    @Test
    public void testGetPathReturnsRawValue() {
        // Arrange
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        Context mockContext = mock(Context.class);
        when(mockContext.getProperty("myVar")).thenReturn("resolvedValue");
        definer.setContext(mockContext);

        String rawPath = "${myVar}/subdir/file.txt";
        definer.setPath(rawPath);

        // Act
        String result = definer.getPath();

        // Assert – the raw, un‑substituted value is returned
        assertEquals("${myVar}/subdir/file.txt", result);
        // No interaction with the context should have happened yet
        verifyNoInteractions(mockContext);
    }

    /**
     * The variable substitution is performed inside {@code getPropertyValue()},
     * which ultimately calls {@link OptionHelper#substVars(String, Context)}.
     * This test confirms that the substitution occurs and that the context is
     * consulted exactly once for the variable.
     */
    @Test
    public void testGetPropertyValueResolvesVariables() throws Exception {
        // Arrange – create a temporary file that will be referenced via a placeholder
        java.io.File realFile = temporaryFolder.newFile("testFile.txt");
        String placeholder = "${myVar}";
        String rawPath = placeholder + "/" + realFile.getName();

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        Context mockContext = mock(Context.class);
        // The placeholder should resolve to the temporary folder's absolute path
        when(mockContext.getProperty("myVar")).thenReturn(temporaryFolder.getRoot().getAbsolutePath());
        definer.setContext(mockContext);
        definer.setPath(rawPath);

        // Act – ask the definer for its property value (which checks file existence)
        String propertyValue = definer.getPropertyValue();

        // Assert – the file exists, so the property value should be "true"
        assertEquals("true", propertyValue);
        // Verify that the context was queried exactly once for the placeholder
        verify(mockContext, times(1)).getProperty("myVar");
    }
}
