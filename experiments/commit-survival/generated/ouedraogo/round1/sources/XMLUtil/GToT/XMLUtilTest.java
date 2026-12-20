package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class XMLUtilTest {

    /**
     * A very small concrete implementation of {@link StatusManager} that satisfies the
     * interface contract without performing any real logging work.  It is used only
     * to supply a non‑null argument to {@link XMLUtil#checkIfWellFormed(URL, StatusManager)}.
     */
    private static class SimpleStatusManager implements StatusManager {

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
    }

    /**
     * Verify that the well‑formedness check returns the default value (0) when
     * supplied with a normal, reachable URL and a valid {@link StatusManager}.
     */
    @Test
    public void testCheckIfWellFormed_WithValidUrlAndStatusManager() throws MalformedURLException {
        URL url = new URL("file:/tmp/dummy.xml"); // the file does not need to exist for the stub implementation
        StatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Expected checkIfWellFormed to return 0 for a valid URL and StatusManager", 0, result);
    }

    /**
     * The current implementation does not dereference the {@link URL} argument,
     * therefore a {@code null} URL should simply result in the default return
     * value without throwing {@link NullPointerException}.
     */
    @Test
    public void testCheckIfWellFormed_WithNullUrl() {
        URL url = null;
        StatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Expected checkIfWellFormed to return 0 when URL is null", 0, result);
    }

    /**
     * The method also does not interact with the {@link StatusManager} instance,
     * so passing {@code null} should be safe and return the default value.
     */
    @Test
    public void testCheckIfWellFormed_WithNullStatusManager() throws MalformedURLException {
        URL url = new URL("file:/tmp/dummy.xml");
        StatusManager sm = null;

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Expected checkIfWellFormed to return 0 when StatusManager is null", 0, result);
    }

    /**
     * Supplying a URL that points to a non‑existent resource should not affect the
     * current stub implementation – it must still return 0 and not raise an
     * exception such as {@link java.io.IOException}.
     */
    @Test
    public void testCheckIfWellFormed_WithNonExistentResource() throws MalformedURLException {
        URL url = new URL("file:/this/path/does/not/exist.xml");
        StatusManager sm = new SimpleStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals("Expected checkIfWellFormed to return 0 for a non‑existent resource", 0, result);
    }

    /**
     * Verify that the public constants expose the expected integer values.
     */
    @Test
    public void testConstantsValues() {
        assertEquals("ILL_FORMED constant should be 1", 1, XMLUtil.ILL_FORMED);
        assertEquals("UNRECOVERABLE_ERROR constant should be 2", 2, XMLUtil.UNRECOVERABLE_ERROR);
    }
}
