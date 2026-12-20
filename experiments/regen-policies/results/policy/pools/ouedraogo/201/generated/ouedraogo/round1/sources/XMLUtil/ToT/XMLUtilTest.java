package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link XMLUtil#checkIfWellFormed(URL, StatusManager)}.
 *
 * <p>Three “experts” each contributed one test case:
 * <ol>
 *   <li>Well‑formed XML – happy path.</li>
 *   <li>Malformed XML – error path.</li>
 *   <li>Invalid arguments (null URL / null StatusManager) – defensive programming.</li>
 * </ol>
 *
 * <p>All tests use a tiny, concrete {@link SimpleStatusManager} implementation that records
 * the {@link Status} objects added by the method under test.  No external mocking frameworks
 * are used; only the public API shown in the problem statement is exercised.
 */
public class XMLUtilTest {

    /** Simple in‑memory implementation of {@link StatusManager}. */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listeners = new ArrayList<>();

        @Override
        public void add(Status status) {
            if (status != null) {
                statusList.add(status);
            }
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return Collections.unmodifiableList(new ArrayList<>(statusList));
        }

        @Override
        public int getCount() {
            return statusList.size();
        }

        @Override
        public boolean add(StatusListener listener) {
            return listeners.add(listener);
        }

        @Override
        public void remove(StatusListener listener) {
            listeners.remove(listener);
        }

        @Override
        public void clear() {
            statusList.clear();
            listeners.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.unmodifiableList(new ArrayList<>(listeners));
        }
    }

    private SimpleStatusManager statusManager;
    private List<File> tempFiles;   // keep track of files we create so we can delete them

    @Before
    public void setUp() {
        statusManager = new SimpleStatusManager();
        tempFiles = new ArrayList<>();
    }

    @After
    public void tearDown() {
        // clean up all temporary files created during the tests
        for (File f : tempFiles) {
            if (f.exists()) {
                f.delete();
            }
        }
        tempFiles.clear();
    }

    /**
     * Helper that writes {@code content} to a temporary file and returns its {@link URL}.
     */
    private URL writeTempFile(String content) throws Exception {
        File tmp = File.createTempFile("xmlutil-test-", ".xml");
        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write(content);
        }
        tempFiles.add(tmp);
        return tmp.toURI().toURL();
    }

    /**
     * Expert #1 – Happy path: a well‑formed XML document should be reported as well‑formed.
     * Expected return value: {@code 0} (the current stub implementation returns 0 for any input).
     * No error {@link Status} objects should be added to the {@link StatusManager}.
     */
    @Test
    public void expert1_wellFormedXml_returnsZeroAndNoErrors() throws Exception {
        // arrange
        String wellFormed = "<root><child attr=\"value\"/></root>";
        URL url = writeTempFile(wellFormed);

        // act
        int result = XMLUtil.checkIfWellFormed(url, statusManager);

        // assert
        assertEquals("Well‑formed XML should return 0 (stub behaviour)", 0, result);
        assertEquals("No status should have been recorded for a well‑formed document",
                0, statusManager.getCount());
    }

    /**
     * Expert #2 – Error path: a malformed XML document should be detected.
     * Expected return value according to the public constants: {@link XMLUtil#ILL_FORMED}.
     * The {@link StatusManager} should contain at least one {@link Status} describing the problem.
     *
     * <p>Because the current implementation of {@code XMLUtil.checkIfWellFormed}
     * is a stub that always returns {@code 0}, this test will fail until the method
     * is correctly implemented – exactly what the test is meant to reveal.
     */
    @Test
    public void expert2_malformedXml_returnsIllFormedAndRecordsError() throws Exception {
        // arrange: missing closing tag for <child>
        String malformed = "<root><child></root>";
        URL url = writeTempFile(malformed);

        // act
        int result = XMLUtil.checkIfWellFormed(url, statusManager);

        // assert expected contract (will currently fail)
        assertEquals("Malformed XML should be reported as ILL_FORMED",
                XMLUtil.ILL_FORMED, result);
        assertTrue("At least one error Status should be recorded for malformed XML",
                statusManager.getCount() > 0);
    }

    /**
     * Expert #3 – Defensive programming: passing {@code null} arguments.
     * The method should treat a {@code null} URL as an unrecoverable error and return
     * {@link XMLUtil#UNRECOVERABLE_ERROR}.  A {@code null} {@link StatusManager} should
     * cause the same error code because the method cannot report diagnostics.
     *
     * <p>If the implementation throws {@link NullPointerException} instead, the test
     * will also capture that as a failure, prompting a clarification of the contract.
     */
    @Test
    public void expert3_nullArguments_returnUnrecoverableError() {
        // ----- case 1: null URL -----
        try {
            int result = XMLUtil.checkIfWellFormed(null, statusManager);
            assertEquals("Null URL should yield UNRECOVERABLE_ERROR", XMLUtil.UNRECOVERABLE_ERROR, result);
        } catch (Exception e) {
            fail("Method threw an exception for null URL: " + e);
        }

        // ----- case 2: null StatusManager -----
        try {
            URL dummy = null;
            try {
                dummy = new URL("file:/nonexistent.xml");
            } catch (Exception ignored) { }
            int result = XMLUtil.checkIfWellFormed(dummy, null);
            assertEquals("Null StatusManager should yield UNRECOVERABLE_ERROR", XMLUtil.UNRECOVERABLE_ERROR, result);
        } catch (Exception e) {
            fail("Method threw an exception for null StatusManager: " + e);
        }
    }
}
