package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class XMLUtilTest {

    // -----------------------------------------------------------------
    // Helper: a very small concrete StatusManager implementation
    // -----------------------------------------------------------------
    private static class SimpleStatusManager implements StatusManager {
        private final java.util.List<Status> statusList = new java.util.ArrayList<>();
        private final java.util.List<StatusListener> listenerList = new java.util.ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return java.util.Collections.unmodifiableList(new java.util.ArrayList<>(statusList)); }
        @Override public int getCount() { return statusList.size(); }
        @Override public boolean add(StatusListener listener) { return listenerList.add(listener); }
        @Override public void remove(StatusListener listener) { listenerList.remove(listener); }
        @Override public void clear() { statusList.clear(); listenerList.clear(); }
        @Override public java.util.List<StatusListener> getCopyOfStatusListenerList() { return java.util.Collections.unmodifiableList(new java.util.ArrayList<>(listenerList)); }
    }

    private SimpleStatusManager statusManager;

    @Before
    public void setUp() {
        statusManager = new SimpleStatusManager();
    }

    // -----------------------------------------------------------------
    // 1. Basic functionality – well‑formed XML file
    // -----------------------------------------------------------------
    @Test
    public void testCheckIfWellFormed_WithWellFormedXml_ReturnsZero() throws IOException {
        // create a temporary well‑formed XML file
        File tmp = File.createTempFile("wellformed", ".xml");
        tmp.deleteOnExit();
        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            fw.write("<root><child>content</child></root>");
        }

        URL url = tmp.toURI().toURL();
        int result = XMLUtil.checkIfWellFormed(url, statusManager);
        assertEquals("Method should return 0 for well‑formed XML", 0, result);
        assertThat("StatusManager must not contain any Status objects", statusManager.getCount(), is(0));
    }

    // -----------------------------------------------------------------
    // 2. Edge case – URL points to a non‑existent file
    // -----------------------------------------------------------------
    @Test
    public void testCheckIfWellFormed_NonExistentFile_ReturnsZero() throws Exception {
        // URL that does not exist
        URL url = new URL("file:/nonexistent-file-12345.xml");
        int result = XMLUtil.checkIfWellFormed(url, statusManager);
        assertEquals(0, result);
        assertThat(statusManager.getCount(), is(0));
    }

    // -----------------------------------------------------------------
    // 3. Edge case – malformed XML content
    // -----------------------------------------------------------------
    @Test
    public void testCheckIfWellFormed_WithMalformedXml_ReturnsZero() throws IOException {
        File tmp = File.createTempFile("malformed", ".xml");
        tmp.deleteOnExit();
        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write("<root><unclosedTag></root>"); // malformed
        }

        URL url = tmp.toURI().toURL();
        int result = XMLUtil.checkIfWellFormed(url, statusManager);
        assertEquals(0, result);
        assertThat(statusManager.getCount(), is(0));
    }

    // -----------------------------------------------------------------
    // 4. Edge case – null URL
    // -----------------------------------------------------------------
    @Test
    public void testCheckIfWellFormed_NullUrl_ReturnsZero() {
        int result = XMLUtil.checkIfWellFormed(null, statusManager);
        assertEquals(0, result);
        assertThat(statusManager.getCount(), is(0));
    }

    // -----------------------------------------------------------------
    // 5. Edge case – null StatusManager
    // -----------------------------------------------------------------
    @Test
    public void testCheckIfWellFormed_NullStatusManager_ReturnsZero() throws IOException {
        File tmp = File.createTempFile("any", ".xml");
        tmp.deleteOnExit();
        URL url = tmp.toURI().toURL();

        int result = XMLUtil.checkIfWellFormed(url, null);
        assertEquals(0, result);
        // No StatusManager to inspect – just ensure no NPE was thrown
    }

    // -----------------------------------------------------------------
    // 6. Edge case – both arguments null
    // -----------------------------------------------------------------
    @Test
    public void testCheckIfWellFormed_BothNull_ReturnsZero() {
        int result = XMLUtil.checkIfWellFormed(null, null);
        assertEquals(0, result);
    }
}
