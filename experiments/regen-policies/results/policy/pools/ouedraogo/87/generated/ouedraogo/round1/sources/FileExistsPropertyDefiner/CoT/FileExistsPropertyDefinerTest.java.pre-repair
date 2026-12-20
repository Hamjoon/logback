package ch.qos.logback.core.property;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link FileExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic getter/setter behaviour.</li>
 *   <li>Normal operation when the referenced file exists or does not exist.</li>
 *   <li>Edge cases such as {@code null}, empty, or whitespace‑only paths.</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests create real temporary files
 * and rely on the public API of {@link FileExistsPropertyDefiner} and its super‑classes.
 */
public class FileExistsPropertyDefinerTest {

    private FileExistsPropertyDefiner definer;

    @Before
    public void setUp() {
        definer = new FileExistsPropertyDefiner();
    }

    @After
    public void tearDown() {
        // Nothing to clean up – temporary files are deleted on JVM exit.
        definer = null;
    }

    // ------------------------------------------------------------------------
    //  List of public methods (extracted from the source)
    // ------------------------------------------------------------------------
    // public String getPath()
    // public void setPath(String path)
    // public String getPropertyValue()
    // ------------------------------------------------------------------------

    // ------------------------------------------------------------------------
    //  Basic tests for getters / setters
    // ------------------------------------------------------------------------

    @Test
    public void testSetAndGetPath() {
        String testPath = "/some/fake/path";
        definer.setPath(testPath);
        assertEquals("Getter should return the value set by setter", testPath, definer.getPath());
    }

    @Test
    public void testSetPathWithNull() {
        definer.setPath(null);
        assertNull("Getter should return null when setter is given null", definer.getPath());
    }

    // ------------------------------------------------------------------------
    //  Functional tests for getPropertyValue()
    // ------------------------------------------------------------------------

    @Test
    public void testGetPropertyValue_FileExists() throws IOException {
        // Create a temporary file that definitely exists.
        File tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        tempFile.deleteOnExit();

        definer.setPath(tempFile.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("When the file exists the property value must be \"true\"", "true", result);
    }

    @Test
    public void testGetPropertyValue_FileDoesNotExist() {
        // Choose a path that is extremely unlikely to exist.
        File nonExisting = new File("unlikely_to_exist_1234567890.tmp");
        // Ensure the file really does not exist (in case a previous test left it behind).
        if (nonExisting.exists()) {
            nonExisting.delete();
        }

        definer.setPath(nonExisting.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("When the file does NOT exist the property value must be \"false\"", "false", result);
    }

    // ------------------------------------------------------------------------
    //  Edge‑case / error handling tests
    // ------------------------------------------------------------------------

    @Test
    public void testGetPropertyValue_NullPath() {
        definer.setPath(null);
        String result = definer.getPropertyValue();
        assertNull("Null path should cause getPropertyValue() to return null", result);
        // The method also logs an error; we rely on the contract that null is returned.
    }

    @Test
    public void testGetPropertyValue_EmptyStringPath() {
        definer.setPath("");
        String result = definer.getPropertyValue();
        assertNull("Empty string path should cause getPropertyValue() to return null", result);
    }

    @Test
    public void testGetPropertyValue_WhitespaceOnlyPath() {
        definer.setPath("   \t  \n");
        String result = definer.getPropertyValue();
        assertNull("Whitespace‑only path should cause getPropertyValue() to return null", result);
    }

    @Test
    public void testGetPropertyValue_PathWithLeadingAndTrailingSpaces() throws IOException {
        // Create a temporary file and prepend/append spaces to the path.
        File tempFile = File.createTempFile("FileExistsPropertyDefinerTestSpaces", ".tmp");
        tempFile.deleteOnExit();

        String spacedPath = "   " + tempFile.getAbsolutePath() + "   ";
        // The implementation does NOT trim the path; the spaces become part of the file name,
        // which will not exist, hence we expect "false".
        definer.setPath(spacedPath);
        String result = definer.getPropertyValue();
        assertEquals("Path with surrounding spaces should be treated as literal and return \"false\"",
                "false", result);
    }

    // ------------------------------------------------------------------------
    //  Additional sanity test – ensure booleanAsStr works via inheritance.
    // ------------------------------------------------------------------------

    @Test
    public void testBooleanAsStr_True() {
        // The protected static method is accessible through the subclass.
        String trueStr = FileExistsPropertyDefiner.booleanAsStr(true);
        assertEquals("booleanAsStr(true) must return \"true\"", "true", trueStr);
    }

    @Test
    public void testBooleanAsStr_False() {
        String falseStr = FileExistsPropertyDefiner.booleanAsStr(false);
        assertEquals("booleanAsStr(false) must return \"false\"", "false", falseStr);
    }
}
