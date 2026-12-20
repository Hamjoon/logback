package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.*;

public class IncludeAction_filePathAsURL_6_SBTest {

    @Test
    public void testFilePathAsURL() throws Exception {
        // 1. Absolute path test
        File tempFile = File.createTempFile("includeActionTest", ".txt");
        tempFile.deleteOnExit();
        String absolutePath = tempFile.getAbsolutePath();

        IncludeAction includeAction = new IncludeAction();
        URL urlFromMethod = includeAction.filePathAsURL(absolutePath);
        URL expectedUrl = tempFile.toURI().toURL();

        assertEquals("URL for absolute path should match expected", expectedUrl, urlFromMethod);

        // 2. Relative path test (relative to current working directory)
        File cwd = new File(System.getProperty("user.dir"));
        File relativeFile = new File(cwd, "relativeIncludeTest.txt");
        // Ensure the file exists for the conversion (content not needed)
        if (!relativeFile.createNewFile()) {
            // If it already exists, that's fine.
        }
        relativeFile.deleteOnExit();

        String relativePath = relativeFile.getPath(); // may contain "./" etc.
        URL urlFromRelative = includeAction.filePathAsURL(relativePath);
        URL expectedRelativeUrl = relativeFile.toURI().toURL();

        assertEquals("URL for relative path should match expected", expectedRelativeUrl, urlFromRelative);

        // 3. Path containing spaces
        File spaceFile = new File(cwd, "file with spaces.txt");
        if (!spaceFile.createNewFile()) {
            // ignore if already exists
        }
        spaceFile.deleteOnExit();

        String spacePath = spaceFile.getPath();
        URL urlFromSpace = includeAction.filePathAsURL(spacePath);
        URL expectedSpaceUrl = spaceFile.toURI().toURL();

        assertEquals("URL for path containing spaces should match expected", expectedSpaceUrl, urlFromSpace);
    }
}
