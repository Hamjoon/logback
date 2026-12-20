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

    /**
     * A very small, in‑memory implementation of {@link StatusManager}
     * that records added {@link Status} objects and listeners.
     * This class is used only for the purpose of exercising {@link XMLUtil#checkIfWellFormed(URL, StatusManager)}.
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
            listenerList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listenerList);
        }
    }

    @Test
    public void testConstants() {
        assertEquals("ILL_FORMED constant must be 1", 1, XMLUtil.ILL_FORMED);
        assertEquals("UNRECOVERABLE_ERROR constant must be 2", 2, XMLUtil.UNRECOVERABLE_ERROR);
    }

    @Test
    public void testCheckIfWellFormed_WithValidUrlAndStatusManager() throws MalformedURLException {
        URL url = new URL("http://example.com");
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Method should return 0 for a valid URL and a non‑null StatusManager", 0, result);
        assertEquals("StatusManager should remain empty after invocation", 0, sm.getCount());
    }

    @Test
    public void testCheckIfWellFormed_WithNullUrl() {
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(null, sm);
        assertEquals("Method should return 0 when URL is null", 0, result);
        assertEquals("StatusManager should remain unchanged when URL is null", 0, sm.getCount());
    }

    @Test
    public void testCheckIfWellFormed_WithNullStatusManager() throws MalformedURLException {
        URL url = new URL("file:/tmp/test.xml");

        // Passing null as the StatusManager should not throw an exception
        int result = XMLUtil.checkIfWellFormed(url, null);
        assertEquals("Method should return 0 when StatusManager is null", 0, result);
    }

    @Test
    public void testCheckIfWellFormed_WithBothParametersNull() {
        int result = XMLUtil.checkIfWellFormed(null, null);
        assertEquals("Method should return 0 when both parameters are null", 0, result);
    }

    @Test
    public void testCheckIfWellFormed_DoesNotModifyStatusManager() throws MalformedURLException {
        URL url = new URL("http://example.org");
        SimpleStatusManager sm = new SimpleStatusManager();

        // Pre‑populate the manager with a dummy status to ensure it is untouched
        sm.add(new Status() {
            @Override public String getMessage() { return "dummy"; }
            @Override public int getLevel() { return 0; }
            @Override public Throwable getThrowable() { return null; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
            @Override public Object getOrigin() { return null; }
        });

        int initialCount = sm.getCount();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Method should still return 0", 0, result);
        assertEquals("StatusManager count must stay unchanged", initialCount, sm.getCount());
        assertEquals("Stored status must be the same instance", "dummy", sm.getCopyOfStatusList().get(0).getMessage());
    }
}
