package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigurationWatchList}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (basic behaviour)</li>
 *   <li>Edge‑case handling (null URLs, non‑file URLs, empty watch list)</li>
 *   <li>State‑cloning semantics</li>
 *   <li>Change‑detection logic (file modification)</li>
 *   <li>Correct copying of internal collections</li>
 * </ul>
 *
 * No mocking is used – only real objects created with the public API of the
 * class and the standard JDK.
 */
public class ConfigurationWatchListTest {

    private ConfigurationWatchList watchList;
    private File tempFile;          // a real temporary file used by many tests
    private URL tempFileUrl;        // URL pointing to {@code tempFile}
    private File tempFileWithSpace; // file whose name contains a space (tests URLDecoder)
    private URL tempFileWithSpaceUrl;

    @Before
    public void setUp() throws IOException {
        watchList = new ConfigurationWatchList();

        // ordinary temporary file
        tempFile = File.createTempFile("cwlTest", ".tmp");
        tempFile.deleteOnExit();
        tempFileUrl = tempFile.toURI().toURL();

        // temporary file whose name contains a space – to verify URLDecoder handling
        File dir = tempFile.getParentFile();
        tempFileWithSpace = new File(dir, "cwl test space.tmp");
        if (!tempFileWithSpace.createNewFile()) {
            throw new IOException("Could not create file with space in its name");
        }
        tempFileWithSpace.deleteOnExit();
        tempFileWithSpaceUrl = tempFileWithSpace.toURI().toURL();
    }

    @After
    public void tearDown() {
        // Explicit deletion is not required – deleteOnExit() already registered.
        // Reset the instance for safety.
        watchList = null;
    }

    // -----------------------------------------------------------------------
    // 1. buildClone()
    // -----------------------------------------------------------------------

    @Test
    public void testBuildCloneCreatesDeepCopy() throws Exception {
        // arrange – populate the original instance
        watchList.setMainURL(tempFileUrl);
        watchList.addToWatchList(tempFileWithSpaceUrl);

        // act
        ConfigurationWatchList clone = watchList.buildClone();

        // assert – same logical state
        assertEquals(watchList.getMainURL(), clone.getMainURL());
        assertThat(clone.getCopyOfFileWatchList(),
                containsInAnyOrder(tempFile, tempFileWithSpace));

        // mutate original and verify clone is unaffected (deep copy)
        watchList.clear();
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());

        // clone should still retain the data
        assertEquals(tempFileUrl, clone.getMainURL());
        assertThat(clone.getCopyOfFileWatchList(),
                containsInAnyOrder(tempFile, tempFileWithSpace));
    }

    // -----------------------------------------------------------------------
    // 2. clear()
    // -----------------------------------------------------------------------

    @Test
    public void testClearResetsState() {
        watchList.setMainURL(tempFileUrl);
        watchList.addToWatchList(tempFileWithSpaceUrl);
        assertNotNull(watchList.getMainURL());
        assertFalse(watchList.getCopyOfFileWatchList().isEmpty());

        watchList.clear();

        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
        assertFalse(watchList.changeDetected()); // no files -> no change
    }

    // -----------------------------------------------------------------------
    // 3. setMainURL(URL)
    // -----------------------------------------------------------------------

    @Test
    public void testSetMainURLAcceptsNull() {
        watchList.setMainURL(null);
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testSetMainURLWithFileProtocolAddsFile() {
        watchList.setMainURL(tempFileUrl);
        assertEquals(tempFileUrl, watchList.getMainURL());

        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertEquals(tempFile.getAbsoluteFile(), list.get(0).getAbsoluteFile());
    }

    @Test
    public void testSetMainURLWithNonFileProtocolIsIgnored() throws MalformedURLException {
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.setMainURL(httpUrl);

        assertEquals(httpUrl, watchList.getMainURL()); // mainURL is stored even if not a file
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    // -----------------------------------------------------------------------
    // 4. addToWatchList(URL)
    // -----------------------------------------------------------------------

    @Test
    public void testAddToWatchListWithFileUrlAddsFile() {
        watchList.addToWatchList(tempFileUrl);
        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertEquals(tempFile.getAbsoluteFile(), list.get(0).getAbsoluteFile());
    }

    @Test
    public void testAddToWatchListWithNonFileUrlIsIgnored() throws MalformedURLException {
        URL ftpUrl = new URL("ftp://example.com/resource");
        watchList.addToWatchList(ftpUrl);
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testAddToWatchListHandlesUrlWithSpaces() {
        watchList.addToWatchList(tempFileWithSpaceUrl);
        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertEquals(tempFileWithSpace.getAbsoluteFile(),
                list.get(0).getAbsoluteFile());
    }

    // -----------------------------------------------------------------------
    // 5. getMainURL()
    // -----------------------------------------------------------------------

    @Test
    public void testGetMainURLReturnsPreviouslySetValue() {
        watchList.setMainURL(tempFileUrl);
        assertEquals(tempFileUrl, watchList.getMainURL());
    }

    // -----------------------------------------------------------------------
    // 6. getCopyOfFileWatchList()
    // -----------------------------------------------------------------------

    @Test
    public void testGetCopyOfFileWatchListReturnsIndependentCopy() {
        watchList.addToWatchList(tempFileUrl);
        List<File> copy1 = watchList.getCopyOfFileWatchList();
        List<File> copy2 = watchList.getCopyOfFileWatchList();

        // The two returned lists must be distinct objects
        assertNotSame(copy1, copy2);
        // Modifying one must not affect the other nor the internal list
        copy1.clear();
        assertEquals(1, watchList.getCopyOfFileWatchList().size());
        assertEquals(0, copy1.size());
    }

    // -----------------------------------------------------------------------
    // 7. changeDetected()
    // -----------------------------------------------------------------------

    @Test
    public void testChangeDetectedReturnsFalseWhenNoChanges() {
        watchList.addToWatchList(tempFileUrl);
        assertFalse(watchList.changeDetected());
    }

    @Test
    public void testChangeDetectedReturnsTrueAfterFileModification() throws IOException, InterruptedException {
        watchList.addToWatchList(tempFileUrl);

        // Ensure the file's timestamp is definitely older than the new one
        long original = tempFile.lastModified();
        // Sleep a little to guarantee a different timestamp on most filesystems
        Thread.sleep(1100);
        boolean touched = tempFile.setLastModified(System.currentTimeMillis());
        assertTrue("Failed to modify file timestamp", touched);
        assertNotEquals(original, tempFile.lastModified());

        assertTrue(watchList.changeDetected());
    }

    @Test
    public void testChangeDetectedWithEmptyWatchListIsFalse() {
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
        assertFalse(watchList.changeDetected());
    }

    @Test
    public void testChangeDetectedIgnoresFilesThatRemainUnchanged() throws IOException {
        // create a second temporary file
        File other = File.createTempFile("cwlOther", ".tmp");
        other.deleteOnExit();
        URL otherUrl = other.toURI().toURL();

        watchList.addToWatchList(tempFileUrl);
        watchList.addToWatchList(otherUrl);

        // modify only the first file
        long later = System.currentTimeMillis() + 2000;
        tempFile.setLastModified(later);

        assertTrue(watchList.changeDetected());
    }

    // -----------------------------------------------------------------------
    // 8. convertToFile() – indirect testing via public API
    // -----------------------------------------------------------------------

    @Test
    public void testConvertToFileHandlesFileProtocolAndDecoding() {
        // The URL contains an encoded space (%20) because of the file name.
        String encodedPath = tempFileWithSpaceUrl.getFile(); // already encoded
        assertTrue(encodedPath.contains("%20") || encodedPath.contains(" "));

        // Adding via public API triggers convertToFile internally.
        watchList.addToWatchList(tempFileWithSpaceUrl);
        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertEquals(tempFileWithSpace.getAbsoluteFile(),
                list.get(0).getAbsoluteFile());
    }

    @Test
    public void testConvertToFileReturnsNullForNonFileProtocol() throws MalformedURLException {
        URL mailto = new URL("mailto:user@example.com");
        // Directly invoke the package‑private method via reflection to verify its result.
        try {
            java.lang.reflect.Method m = ConfigurationWatchList.class
                    .getDeclaredMethod("convertToFile", URL.class);
            m.setAccessible(true);
            Object result = m.invoke(watchList, mailto);
            assertNull(result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

}
