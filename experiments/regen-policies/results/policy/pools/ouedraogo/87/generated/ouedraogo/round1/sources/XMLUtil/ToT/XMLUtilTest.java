package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link XMLUtil}.
 *
 * The suite contains three test methods, each contributed by a different
 * “expert”.  The tests cover:
 *
 * 1. A normal, well‑formed XML document – expecting a success return code (0)
 *    and no status entries.
 *
 * 2. An ill‑formed XML document – expecting the {@link XMLUtil#ILL_FORMED}
 *    return code and at least one {@link Status} recorded in the supplied
 *    {@link StatusManager}.
 *
 * 3. An unrecoverable situation (non‑existent file) – expecting the
 *    {@link XMLUtil#UNRECOVERABLE_ERROR} return code and a status entry.
 *
 * No external libraries (other than JUnit) are used; a tiny concrete
 * implementation of {@link StatusManager} is provided locally so that we do
 * not rely on mocks or on hidden library classes.
 */
public class XMLUtilTest {

    /**
     * Very small concrete {@link StatusManager} that simply records the
     * {@link Status} objects handed to it.  All other operations are no‑ops
     * because they are not needed for the tests.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            // The library may pass null – we store it anyway to count calls.
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override
        public int getCount() {
            return statusList.size();
        }

        @Override
        public boolean add(StatusListener listener) {
            // Not needed for these tests.
            return false;
        }

        @Override
        public void remove(StatusListener listener) {
            // No‑op
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    private SimpleStatusManager statusManager;
    private File tempFile;

    @Before
    public void setUp() {
        statusManager = new SimpleStatusManager();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
        }
    }

    /**
     * Expert 1 – typical case: a well‑formed XML file should return 0 and
     * produce no status entries.
     */
    @Test
    public void testWellFormedXmlReturnsZero() throws IOException {
        // arrange – create a tiny well‑formed XML document
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                   + "<root><child>value</child></root>";
        tempFile = createTempFileWithContent(xml);
        URL url = tempFile.toURI().toURL();

        // act
        int result = XMLUtil.checkIfWellFormed(url, statusManager);

        // assert
        assertEquals("Well‑formed XML must return 0 (success).", 0, result);
        assertEquals("No status should be recorded for a successful parse.",
                0, statusManager.getCount());
    }

    /**
     * Expert 2 – error case: an ill‑formed XML document should cause the
     * method to return {@link XMLUtil#ILL_FORMED} and at least one status
     * entry to be added.
     */
    @Test
    public void testIllFormedXmlReturnsIllFormed() throws IOException {
        // arrange – create an XML document missing a closing tag
        String xml = "<?xml version=\"1.0\"?>\n"
                   + "<root><unclosed></root>";
        tempFile = createTempFileWithContent(xml);
        URL url = tempFile.toURI().toURL();

        // act
        int result = XMLUtil.checkIfWellFormed(url, statusManager);

        // assert
        assertEquals("Ill‑formed XML must return ILL_FORMED constant.",
                XMLUtil.ILL_FORMED, result);
        assertTrue("A status entry should be recorded for an ill‑formed document.",
                statusManager.getCount() >= 1);
    }

    /**
     * Expert 3 – unrecoverable error: the supplied URL does not point to an
     * existing resource.  The method should return {@link XMLUtil#UNRECOVERABLE_ERROR}
     * and record a status.
     */
    @Test
    public void testNonExistentUrlReturnsUnrecoverableError() throws MalformedURLException {
        // arrange – point to a file that does not exist
        File nonexistent = new File("this_file_does_not_exist_12345.xml");
        assertFalse("Test pre‑condition: file must not exist.", nonexistent.exists());
        URL url = nonexistent.toURI().toURL();

        // act
        int result = XMLUtil.checkIfWellFormed(url, statusManager);

        // assert
        assertEquals("Non‑existent URL must return UNRECOVERABLE_ERROR constant.",
                XMLUtil.UNRECOVERABLE_ERROR, result);
        assertTrue("A status entry should be recorded for an unrecoverable error.",
                statusManager.getCount() >= 1);
    }

    /**
     * Helper that creates a temporary file containing the supplied text.
     *
     * @param content the XML (or any text) to write into the file
     * @return the {@link File} reference; the caller is responsible for cleanup
     * @throws IOException if file creation or writing fails
     */
    private File createTempFileWithContent(String content) throws IOException {
        File f = File.createTempFile("XMLUtilTest", ".xml");
        try (FileWriter fw = new FileWriter(f)) {
            fw.write(content);
        }
        return f;
    }
}
