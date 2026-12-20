package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class XMLUtilTest {

    /** --------------------------------------------------------------------
     *  A very small concrete implementation of the {@link StatusManager}
     *  interface.  The implementation does **no** real logging – it only
     *  stores statuses in a list so that the test can verify that
     *  {@code XMLUtil.checkIfWellFormed} does **not** touch the manager.
     *  ----------------------------------------------------------------- */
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
            listenerList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listenerList);
        }
    }

    /** ---------------------------------------------------------------
     *  Verify that the public constants have the expected values.
     *  --------------------------------------------------------------- */
    @Test
    public void testConstantValues() {
        assertEquals("ILL_FORMED constant should be 1", 1, XMLUtil.ILL_FORMED);
        assertEquals("UNRECOVERABLE_ERROR constant should be 2", 2, XMLUtil.UNRECOVERABLE_ERROR);
    }

    /** ---------------------------------------------------------------
     *  Basic happy‑path test: a well‑formed URL and a non‑null
     *  {@link StatusManager} should cause the method to return 0.
     *  --------------------------------------------------------------- */
    @Test
    public void testCheckIfWellFormed_ReturnsZero_WithValidArguments() throws MalformedURLException {
        URL url = new URL("http://example.com");
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Method should return 0 for a valid URL and manager", 0, result);
        // ensure the manager was not modified
        assertEquals("StatusManager should still be empty after call", 0, sm.getCount());
    }

    /** ---------------------------------------------------------------
     *  Edge case: the URL argument is {@code null}.  The current
     *  implementation does not dereference the URL, therefore it must
     *  still return 0 and not throw a {@link NullPointerException}.
     *  --------------------------------------------------------------- */
    @Test
    public void testCheckIfWellFormed_WithNullUrl() {
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(null, sm);
        assertEquals("Method should return 0 when URL is null", 0, result);
        assertEquals("StatusManager should still be empty after call", 0, sm.getCount());
    }

    /** ---------------------------------------------------------------
     *  Edge case: the {@link StatusManager} argument is {@code null}.
     *  The method should still return 0 and not attempt to call any
     *  method on the manager.
     *  --------------------------------------------------------------- */
    @Test
    public void testCheckIfWellFormed_WithNullStatusManager() throws MalformedURLException {
        URL url = new URL("http://example.com");

        int result = XMLUtil.checkIfWellFormed(url, null);
        assertEquals("Method should return 0 when StatusManager is null", 0, result);
    }

    /** ---------------------------------------------------------------
     *  Edge case: both arguments are {@code null}.  The method must
     *  remain robust and simply return 0.
     *  --------------------------------------------------------------- */
    @Test
    public void testCheckIfWellFormed_WithBothNull() {
        int result = XMLUtil.checkIfWellFormed(null, null);
        assertEquals("Method should return 0 when both arguments are null", 0, result);
    }

    /** ---------------------------------------------------------------
     *  Additional sanity check: use a URL that is syntactically valid
     *  but points to a non‑existent resource.  Because the current
     *  implementation does not perform I/O, the return value must still
     *  be 0.
     *  --------------------------------------------------------------- */
    @Test
    public void testCheckIfWellFormed_WithNonExistentResource() throws MalformedURLException {
        URL url = new URL("http://nonexistent.invalid/resource.xml");
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Method should return 0 even for a non‑existent resource", 0, result);
        assertEquals("StatusManager should remain untouched", 0, sm.getCount());
    }
}
