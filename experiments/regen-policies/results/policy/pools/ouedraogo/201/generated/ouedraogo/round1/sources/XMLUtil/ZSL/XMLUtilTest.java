package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class XMLUtilTest {

    /**
     * A tiny concrete implementation of {@link StatusManager} that simply records
     * the statuses and listeners it receives.  This allows the tests to verify that
     * {@link XMLUtil#checkIfWellFormed(URL, StatusManager)} does **not** mutate the
     * manager (the stub implementation always returns {@code 0} and should therefore
     * leave the manager untouched).
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listenerList = new ArrayList<>();

        @Override
        public void add(Status status) {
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
            return listenerList.add(listener);
        }

        @Override
        public void remove(StatusListener listener) {
            listenerList.remove(listener);
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listenerList);
        }
    }

    private SimpleStatusManager statusManager;

    @Before
    public void setUp() {
        statusManager = new SimpleStatusManager();
    }

    @After
    public void tearDown() {
        statusManager.clear();
    }

    /**
     * Verify that the constant values match the documentation.
     */
    @Test
    public void constantsShouldMatchExpectedValues() {
        assertEquals(1, XMLUtil.ILL_FORMED);
        assertEquals(2, XMLUtil.UNRECOVERABLE_ERROR);
    }

    /**
     * The stub implementation of {@code checkIfWellFormed} always returns 0.
     * This test ensures that behaviour for a {@code null} URL argument.
     */
    @Test
    public void checkIfWellFormed_ShouldReturnZero_WhenUrlIsNull() {
        int result = XMLUtil.checkIfWellFormed(null, statusManager);
        assertThat("Result should be 0 for null URL", result, is(0));
        assertThat("StatusManager must remain untouched", statusManager.getCount(), is(0));
    }

    /**
     * Provide a valid, well‑formed XML file and verify that the method still returns 0.
     */
    @Test
    public void checkIfWellFormed_ShouldReturnZero_ForWellFormedXml() throws IOException {
        File tempFile = File.createTempFile("xmlutil-test-", ".xml");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<root>\n");
            writer.write("  <child>content</child>\n");
            writer.write("</root>");
        }

        URL url = tempFile.toURI().toURL();
        int result = XMLUtil.checkIfWellFormed(url, statusManager);
        assertThat("Result should be 0 for a well‑formed XML file", result, is(0));
        assertThat("StatusManager must remain untouched after processing a valid file",
                statusManager.getCount(), is(0));
    }

    /**
     * Provide a URL that points to a non‑existent resource.  The current stub still
     * returns 0, but the test records that no status is added and the method does
     * not throw an exception.
     */
    @Test
    public void checkIfWellFormed_ShouldReturnZero_ForNonExistentUrl() throws Exception {
        // Construct a URL that does not point to any real resource.
        URL bogusUrl = new URL("file", null, -1, "/this/does/not/exist.xml");
        int result = XMLUtil.checkIfWellFormed(bogusUrl, statusManager);
        assertThat("Result should be 0 even for a non‑existent URL", result, is(0));
        assertThat("StatusManager must remain untouched when URL cannot be opened",
                statusManager.getCount(), is(0));
    }

    /**
     * Ensure that multiple invocations do not accumulate any state inside the
     * supplied {@link StatusManager}.
     */
    @Test
    public void multipleInvocations_ShouldLeaveStatusManagerUnchanged() throws IOException {
        URL dummyUrl = new URL("http://example.com/dummy.xml");
        for (int i = 0; i < 5; i++) {
            int result = XMLUtil.checkIfWellFormed(dummyUrl, statusManager);
            assertEquals("Each call must return 0", 0, result);
        }
        assertEquals("After several calls the manager must still contain no statuses",
                0, statusManager.getCount());
    }
}
