package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.XMLUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class XMLUtilTest {

    /**
     * Simple in‑memory implementation of {@link StatusManager} used only for testing.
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

    /**
     * Minimal {@link Status} implementation – the test does not rely on any behaviour,
     * it merely needs an instantiable type.
     */
    private static class SimpleStatus extends Status {
        public SimpleStatus(String msg) {
            super(msg);
        }
    }

    /**
     * Minimal {@link StatusListener} implementation – again, no behaviour is required.
     */
    private static class SimpleStatusListener implements StatusListener {
        @Override
        public void addStatusEvent(Status status) {
            // no‑op
        }
    }

    @Test
    public void testConstantsValues() {
        assertEquals("ILL_FORMED constant should be 1", 1, XMLUtil.ILL_FORMED);
        assertEquals("UNRECOVERABLE_ERROR constant should be 2", 2, XMLUtil.UNRECOVERABLE_ERROR);
    }

    @Test
    public void testCheckIfWellFormedReturnsZeroForNullArguments() {
        int result = XMLUtil.checkIfWellFormed(null, null);
        assertEquals("Method should return 0 when both arguments are null", 0, result);
    }

    @Test
    public void testCheckIfWellFormedReturnsZeroForValidUrlAndManager() throws MalformedURLException {
        URL url = new URL("http://www.example.com/");
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Method should return 0 for a normal URL and a valid StatusManager", 0, result);
    }

    @Test
    public void testCheckIfWellFormedDoesNotModifyStatusManager() throws MalformedURLException {
        URL url = new URL("file:/nonexistent.xml");
        SimpleStatusManager sm = new SimpleStatusManager();

        // Pre‑condition: manager is empty
        assertEquals("Pre‑condition: manager should start empty", 0, sm.getCount());

        // Call the method under test
        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Method should still return 0", 0, result);

        // Post‑condition: manager must still be empty
        assertEquals("StatusManager must remain unchanged after invocation", 0, sm.getCount());
        assertTrue("Status list must be empty", sm.getCopyOfStatusList().isEmpty());
        assertTrue("Listener list must be unchanged", sm.getCopyOfStatusListenerList().isEmpty());
    }

    @Test
    public void testCheckIfWellFormedWithUrlHavingMalformedSyntax() throws MalformedURLException {
        // Even a syntactically invalid URL (as far as the method is concerned) should not affect the result.
        // We construct it via the URL constructor that throws if the syntax is truly malformed.
        // Therefore we use a well‑formed URL that points to a non‑existent resource.
        URL url = new URL("http://[::1]:80/"); // IPv6 loopback, still a legal URL
        SimpleStatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Method should still return 0 for an IPv6 URL", 0, result);
    }

    @Test
    public void testCheckIfWellFormedDoesNotThrowWhenStatusManagerHasListeners() throws MalformedURLException {
        URL url = new URL("http://www.example.com/");
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatusListener());

        // Ensure listener list is not empty before the call
        assertFalse("Listener list should contain at least one listener", sm.getCopyOfStatusListenerList().isEmpty());

        // Invocation must not throw any exception
        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Method should still return 0 even when listeners are registered", 0, result);
    }
}
