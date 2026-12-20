package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class XMLUtilTest {

    /**
     * Minimal concrete implementation of {@link StatusManager} that records
     * added {@link Status} objects and {@link StatusListener}s.
     * This implementation is deliberately simple – it only fulfils the contract
     * required for the tests and does not attempt to emulate any real logging
     * behaviour.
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

    /**
     * Verify that the public constant values are exactly as documented.
     */
    @Test
    public void testConstants() {
        assertEquals("ILL_FORMED constant must be 1", 1, XMLUtil.ILL_FORMED);
        assertEquals("UNRECOVERABLE_ERROR constant must be 2", 2, XMLUtil.UNRECOVERABLE_ERROR);
    }

    /**
     * The current implementation of {@code checkIfWellFormed} always returns 0.
     * This test confirms that behaviour for a typical, non‑null URL and a
     * non‑null {@link StatusManager}.
     */
    @Test
    public void testCheckIfWellFormedWithValidInputs() throws Exception {
        URL url = new URL("http://example.com");
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Method should return 0 for a valid URL and StatusManager", 0, result);
    }

    /**
     * Ensure the method tolerates a {@code null} URL – the stub does not dereference
     * the argument, so it should still return 0.
     */
    @Test
    public void testCheckIfWellFormedWithNullUrl() {
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(null, sm);
        assertEquals("Method should return 0 when URL is null", 0, result);
    }

    /**
     * Ensure the method tolerates a {@code null} {@link StatusManager}.
     */
    @Test
    public void testCheckIfWellFormedWithNullStatusManager() throws Exception {
        URL url = new URL("http://example.com");

        int result = XMLUtil.checkIfWellFormed(url, null);
        assertEquals("Method should return 0 when StatusManager is null", 0, result);
    }

    /**
     * The stub does not interact with the supplied {@link StatusManager}.
     * This test records the manager's state before and after the call to confirm
     * that it remains unchanged.
     */
    @Test
    public void testCheckIfWellFormedDoesNotModifyStatusManager() throws Exception {
        URL url = new URL("http://example.com");
        SimpleStatusManager sm = new SimpleStatusManager();

        // Capture pre‑call state
        int beforeCount = sm.getCount();
        List<Status> beforeStatuses = sm.getCopyOfStatusList();

        XMLUtil.checkIfWellFormed(url, sm);

        // Verify post‑call state is identical
        assertEquals("StatusManager count must stay the same", beforeCount, sm.getCount());
        assertEquals("Status list must stay the same", beforeStatuses, sm.getCopyOfStatusList());
    }
}
