package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link XMLUtil}.
 *
 * <p>The class under test contains only one public static method
 * {@code checkIfWellFormed(URL, StatusManager)} and two public constants.
 * The current implementation is a stub that simply returns {@code 0}
 * and does not interact with the supplied {@link StatusManager}.  The
 * test suite therefore verifies the contract that can be observed
 * without any knowledge of the future implementation:</p>
 *
 * <ul>
 *   <li>It returns {@code 0} for any non‑null arguments.</li>
 *   <li>The supplied {@link StatusManager} remains unchanged
 *       (no {@link Status} objects are added, no listeners are registered).</li>
 *   <li>Passing {@code null} for either argument results in a
 *       {@link NullPointerException} (the method does not guard against nulls).</li>
 *   <li>Typical, edge‑case and error scenarios for the {@code URL}
 *       argument are exercised (well‑formed URL, malformed URL string,
 *       URL that points to a non‑existent resource).</li>
 * </ul>
 *
 * <p>A lightweight concrete implementation of {@link StatusManager}
 * called {@code InMemoryStatusManager} is provided inside the test
 * class.  It records added {@link Status} objects and listeners in
 * memory, allowing us to assert that {@code XMLUtil.checkIfWellFormed}
 * does not mutate the manager.</p>
 */
public class XMLUtilTest {

    /**
     * Minimal in‑memory implementation of {@link StatusManager} used
     * exclusively by the tests.  It stores added {@link Status}
     * instances and listeners in {@link ArrayList}s so their contents
     * can be inspected after the method under test has been invoked.
     */
    private static class InMemoryStatusManager implements StatusManager {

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
            listenerList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listenerList);
        }
    }

    /**
     * Helper that creates a well‑formed {@link URL} pointing to a
     * location that is guaranteed to exist in any JVM: the {@code file:}
     * protocol with an empty path resolves to the current working
     * directory.
     */
    private URL anyValidUrl() throws MalformedURLException {
        return new URL("file:", "", 0, "");
    }

    /**
     * Helper that creates a syntactically correct but non‑existent
     * {@link URL}.  The URL points to a random file in the system's
     * temporary directory.
     */
    private URL nonExistentUrl() throws MalformedURLException {
        String tmp = System.getProperty("java.io.tmpdir");
        // Append a random component to avoid accidental existence.
        String random = "XMLUtilTest_" + System.nanoTime() + ".tmp";
        return new URL("file:" + tmp + "/" + random);
    }

    /**
     * Verify that the method returns the constant {@code 0} for a
     * normal, well‑formed URL and an empty {@link StatusManager}.
     */
    @Test
    public void testCheckIfWellFormed_ReturnsZero_WithValidUrl() throws Exception {
        URL url = anyValidUrl();
        InMemoryStatusManager sm = new InMemoryStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("The stub implementation must return 0", 0, result);
    }

    /**
     * Verify that the {@link StatusManager} is not modified after the
     * call – no {@link Status} objects are added and no listeners are
     * registered.
     */
    @Test
    public void testCheckIfWellFormed_DoesNotMutateStatusManager() throws Exception {
        URL url = anyValidUrl();
        InMemoryStatusManager sm = new InMemoryStatusManager();

        // Pre‑condition checks
        assertTrue("Status list should start empty", sm.getCopyOfStatusList().isEmpty());
        assertTrue("Listener list should start empty", sm.getCopyOfStatusListenerList().isEmpty());

        XMLUtil.checkIfWellFormed(url, sm);

        // Post‑condition checks – both lists must remain unchanged.
        assertTrue("Status list must remain empty after invocation", sm.getCopyOfStatusList().isEmpty());
        assertTrue("Listener list must remain empty after invocation", sm.getCopyOfStatusListenerList().isEmpty());
    }

    /**
     * Supply a URL that is syntactically correct but points to a resource
     * that does not exist.  The current stub still returns {@code 0} and
     * does not touch the status manager.
     */
    @Test
    public void testCheckIfWellFormed_WithNonExistentUrl() throws Exception {
        URL url = nonExistentUrl();
        InMemoryStatusManager sm = new InMemoryStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Even for a non‑existent URL the stub must return 0", 0, result);
        assertTrue("Status manager must stay untouched", sm.getCopyOfStatusList().isEmpty());
    }

    /**
     * Passing {@code null} for the {@link URL} argument is expected to
     * throw a {@link NullPointerException} because the method does not
     * perform null‑checks.
     */
    @Test(expected = NullPointerException.class)
    public void testCheckIfWellFormed_NullUrl_ThrowsNPE() {
        InMemoryStatusManager sm = new InMemoryStatusManager();
        XMLUtil.checkIfWellFormed(null, sm);
    }

    /**
     * Passing {@code null} for the {@link StatusManager} argument is also
     * expected to throw a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testCheckIfWellFormed_NullStatusManager_ThrowsNPE() throws Exception {
        URL url = anyValidUrl();
        XMLUtil.checkIfWellFormed(url, null);
    }

    /**
     * Verify that the public constants expose the expected integer values.
     * These are part of the public API and may be used by callers.
     */
    @Test
    public void testConstantsValues() {
        assertEquals("ILL_FORMED constant must be 1", 1, XMLUtil.ILL_FORMED);
        assertEquals("UNRECOVERABLE_ERROR constant must be 2", 2, XMLUtil.UNRECOVERABLE_ERROR);
    }
}
