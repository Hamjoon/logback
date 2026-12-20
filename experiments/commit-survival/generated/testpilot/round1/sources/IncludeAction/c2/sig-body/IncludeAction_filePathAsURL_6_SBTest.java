package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.*;

public class IncludeAction_filePathAsURL_6_SBTest {

    @Test
    public void testFilePathAsURL() throws Exception {
        IncludeAction action = new IncludeAction();

        // 1. Absolute file path
        File tempFile = File.createTempFile("includeActionTest", ".txt");
        tempFile.deleteOnExit();
        String absolutePath = tempFile.getAbsolutePath();
        URL absoluteUrl = action.filePathAsURL(absolutePath);
        assertEquals("URL for absolute path should match File.toURI().toURL()", tempFile.toURI().toURL(), absoluteUrl);

        // 2. Relative path (relative to the working directory)
        String relativePath = "src";
        URL relativeUrl = action.filePathAsURL(relativePath);
        assertEquals("URL for relative path should match File.toURI().toURL()", new File(relativePath).toURI().toURL(), relativeUrl);

        // 3. Path containing spaces
        File spaceDir = new File(System.getProperty("java.io.tmpdir"), "temp dir with space");
        if (!spaceDir.mkdirs() && !spaceDir.isDirectory()) {
            fail("Failed to create temporary directory with spaces in its name");
        }
        spaceDir.deleteOnExit();
        String spacePath = spaceDir.getAbsolutePath();
        URL spaceUrl = action.filePathAsURL(spacePath);
        assertEquals("URL for path with spaces should be correctly encoded", spaceDir.toURI().toURL(), spaceUrl);
    }
}
