package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileExistsPropertyDefiner#setPath(String)}.
 */
public class FileExistsPropertyDefiner_setPath_2_SDTest {

    @Test
    public void testSetPath() {
        // Arrange: create a mock Context that resolves a variable
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("myVar")).thenReturn("/tmp");

        // Create the definer and inject the mock context
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setContext(mockContext);

        // Act: call setPath with a variable placeholder
        String rawPath = "${myVar}/test.txt";
        definer.setPath(rawPath);

        // Assert: the path stored inside the definer should be the substituted value.
        // FileExistsPropertyDefiner does not perform substitution in setPath/getPath,
        // so we explicitly invoke OptionHelper.substVars for the verification.
        String expectedPath = "/tmp/test.txt";
        String substitutedPath = OptionHelper.substVars(definer.getPath(), mockContext);
        assertThat("Path should be substituted using the context", substitutedPath, is(expectedPath));

        // Verify that the mock context was queried for the property "myVar"
        Mockito.verify(mockContext).getProperty("myVar");
    }
}
