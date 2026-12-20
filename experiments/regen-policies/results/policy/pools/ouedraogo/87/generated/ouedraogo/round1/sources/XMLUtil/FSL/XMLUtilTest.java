package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.net.URL;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class XMLUtilTest {

    /**
     * Verify that the public constants have the expected values.
     */
    @Test
    public void testConstants() {
        assertEquals("ILL_FORMED constant should be 1", 1, XMLUtil.ILL_FORMED);
        assertEquals("UNRECOVERABLE_ERROR constant should be 2", 2, XMLUtil.UNRECOVERABLE_ERROR);
    }

    /**
     * The stub implementation always returns 0, even when both arguments are null.
     */
    @Test
    public void testCheckIfWellFormed_NullUrlAndNullStatusManager() {
        int result = XMLUtil.checkIfWellFormed(null, null);
        assertEquals("Method should return 0 for null arguments", 0, result);
    }

    /**
     * The stub implementation returns 0 for a valid URL and a null StatusManager.
     */
    @Test
    public void testCheckIfWellFormed_ValidUrlAndNullStatusManager() throws Exception {
        URL url = new URL("file:/does/not/matter.xml");
        int result = XMLUtil.checkIfWellFormed(url, null);
        assertEquals("Method should return 0 for a valid URL and null StatusManager", 0, result);
    }

    /**
     * The stub implementation returns 0 when a non‑null StatusManager implementation is supplied.
     * We use a minimal anonymous implementation of the StatusManager interface – this satisfies
     * the “no mocking” rule while still providing a concrete object.
     */
    @Test
    public void testCheckIfWellFormed_NullUrlAndDummyStatusManager() {
        StatusManager dummyStatusManager = new StatusManager() {
            @Override
            public void add(Status status) {
                // no‑op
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

        int result = XMLUtil.checkIfWellFormed(null, dummyStatusManager);
        assertEquals("Method should return 0 when a dummy StatusManager is supplied", 0, result);
    }

    /**
     * The stub implementation returns 0 for a valid URL together with a dummy StatusManager.
     */
    @Test
    public void testCheckIfWellFormed_ValidUrlAndDummyStatusManager() throws Exception {
        URL url = new URL("http://example.com/dummy.xml");
        StatusManager dummyStatusManager = new StatusManager() {
            @Override
            public void add(Status status) { }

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
            public void remove(StatusListener listener) { }

            @Override
            public void clear() { }

            @Override
            public List<StatusListener> getCopyOfStatusListenerList() {
                return Collections.emptyList();
            }
        };

        int result = XMLUtil.checkIfWellFormed(url, dummyStatusManager);
        assertEquals("Method should return 0 for valid URL and dummy StatusManager", 0, result);
    }

    /**
     * Ensure that the method never throws an exception for any combination of arguments.
     */
    @Test
    public void testCheckIfWellFormed_NoExceptionThrown() throws Exception {
        URL[] urls = {
                null,
                new URL("file:/tmp/test.xml"),
                new URL("http://localhost/")
        };

        StatusManager[] managers = {
                null,
                new StatusManager() {
                    @Override public void add(Status status) {}
                    @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
                    @Override public int getCount() { return 0; }
                    @Override public boolean add(StatusListener listener) { return false; }
                    @Override public void remove(StatusListener listener) {}
                    @Override public void clear() {}
                    @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
                }
        };

        for (URL u : urls) {
            for (StatusManager sm : managers) {
                // The method is expected to return 0 and not throw.
                assertEquals("Expected return value 0 for combination url=" + u + " manager=" + sm,
                        0, XMLUtil.checkIfWellFormed(u, sm));
            }
        }
    }
}
