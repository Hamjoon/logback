package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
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

public class XMLUtilTest {

    /**
     * A very small concrete implementation of {@link StatusManager} that stores
     * the {@link Status} objects added to it.  This is **not** a mock – it is a
     * real object created solely for the purpose of the test.
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listenerList = new ArrayList<>();

        @Override
        public void add(Status status) {
            if (status != null) {
                statusList.add(status);
            }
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
            return listenerList.add(listener);
        }

        @Override
        public void remove(StatusListener listener) {
            listenerList.remove(listener);
        }

        @Override
        public void clear() {
            statusList.clear();
            listenerList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listenerList);
        }
    }

    /** -------------------------------------------------------------
     *  Verify that the constant values are exactly as documented.
     *  ------------------------------------------------------------- */
    @Test
    public void testConstantValues() {
        assertEquals("ILL_FORMED constant must be 1", 1, XMLUtil.ILL_FORMED);
        assertEquals("UNRECOVERABLE_ERROR constant must be 2", 2, XMLUtil.UNRECOVERABLE_ERROR);
    }

    /** -------------------------------------------------------------
     *  checkIfWellFormed should gracefully handle a null URL and a null
     *  StatusManager and simply return 0 (the current stub implementation).
     *  ------------------------------------------------------------- */
    @Test
    public void testCheckIfWellFormed_NullUrl_NullStatusManager() {
        int result = XMLUtil.checkIfWellFormed(null, null);
        assertEquals("When both arguments are null the method should return 0", 0, result);
    }

    /** -------------------------------------------------------------
     *  Same as above but with a non‑null StatusManager.  Verify that the
     *  manager is not modified (no Status objects are added).
     *  ------------------------------------------------------------- */
    @Test
    public void testCheckIfWellFormed_NullUrl_NonNullStatusManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        int result = XMLUtil.checkIfWellFormed(null, sm);
        assertEquals("With a null URL the method should still return 0", 0, result);
        assertTrue("StatusManager should contain no statuses after the call", sm.getCopyOfStatusList().isEmpty());
        assertEquals("StatusManager count should be zero", 0, sm.getCount());
    }

    /** -------------------------------------------------------------
     *  Provide a well‑formed temporary XML file and ensure the method
     *  returns 0 and does not record any status entries.
     *  ------------------------------------------------------------- */
    @Test
    public void testCheckIfWellFormed_WithValidXmlFile() throws IOException {
        // Create a temporary file containing a minimal well‑formed XML document.
        File tempFile = File.createTempFile("xmlutil-test", ".xml");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<root><child/></root>");
        }

        URL fileUrl = tempFile.toURI().toURL();
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(fileUrl, sm);
        assertEquals("Method should return 0 for a well‑formed XML file", 0, result);
        assertTrue("No statuses should be added for a well‑formed file", sm.getCopyOfStatusList().isEmpty());
    }

    /** -------------------------------------------------------------
     *  Supply a URL that points to a non‑existent resource.  The current
     *  stub implementation ignores I/O problems and still returns 0.
     *  ------------------------------------------------------------- */
    @Test
    public void testCheckIfWellFormed_WithNonExistentUrl() throws MalformedURLException {
        // Construct a URL that is syntactically valid but does not resolve.
        URL bogusUrl = new URL("file:/this/path/does/not/exist.xml");
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(bogusUrl, sm);
        assertEquals("Even for a non‑existent URL the stub should return 0", 0, result);
        assertTrue("StatusManager must stay empty", sm.getCopyOfStatusList().isEmpty());
    }

    /** -------------------------------------------------------------
     *  Verify that the method does not throw when a valid StatusManager
     *  implementation that throws from its add method is used.  This
     *  confirms the method does not rely on the manager's behaviour.
     *  ------------------------------------------------------------- */
    @Test
    public void testCheckIfWellFormed_StatusManagerThrowsOnAdd() throws MalformedURLException {
        // A deliberately broken manager that throws from add().
        StatusManager brokenManager = new StatusManager() {
            @Override
            public void add(Status status) {
                throw new RuntimeException("Intentional failure");
            }

            @Override
            public List<Status> getCopyOfStatusList() {
                return Collections.emptyList();
            }

            @Override
            public int getCount() {
                return 0;
            }

            @Override
            public boolean add(StatusListener listener) {
                return false;
            }

            @Override
            public void remove(StatusListener listener) {
                // no‑op
            }

            @Override
            public void clear() {
                // no‑op
            }

            @Override
            public List<StatusListener> getCopyOfStatusListenerList() {
                return Collections.emptyList();
            }
        };

        URL dummyUrl = new URL("http://example.com/dummy.xml");
        // The method should simply return 0 and not propagate the exception.
        int result = XMLUtil.checkIfWellFormed(dummyUrl, brokenManager);
        assertEquals("Even if StatusManager.add throws, method must return 0", 0, result);
    }
}
