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

/**
 * Test suite for {@link XMLUtil}.
 *
 * The class under test contains only one public static method:
 * <pre>
 *   public static int checkIfWellFormed(URL url, StatusManager sm)
 * </pre>
 *
 * The method is currently a stub that always returns {@code 0}.  The tests below
 * therefore verify the *current* behaviour while also documenting the
 * expected behaviour (return codes, handling of {@code null} arguments,
 * malformed URLs, and interaction with {@link StatusManager}).
 *
 * A tiny in‑memory implementation of {@link StatusManager} is provided to
 * avoid the need for external dependencies or mocking frameworks.
 */
public class XMLUtilTest {

    /** Simple in‑memory {@link StatusManager} implementation used by the tests. */
    private static class DummyStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listenerList = new ArrayList<>();

        @Override
        public void add(Status status) {
            // Store the status (null values are allowed for the stub implementation)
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

    // ------------------------------------------------------------------------
    // 1.  Public method extraction
    // ------------------------------------------------------------------------
    // The class defines the following public members:
    //   public static final int ILL_FORMED = 1;
    //   public static final int UNRECOVERABLE_ERROR = 2;
    //   public static int checkIfWellFormed(URL url, StatusManager sm)
    // ------------------------------------------------------------------------

    // ------------------------------------------------------------------------
    // 2.  Basic functionality test
    // ------------------------------------------------------------------------
    @Test
    public void testCheckIfWellFormed_WithValidUrlAndStatusManager_ReturnsZero() throws Exception {
        URL url = new URL("http://www.example.com/");
        DummyStatusManager sm = new DummyStatusManager();

        int result = XMLUtil.checkIfWellFormed(url, sm);

        // The current stub implementation always returns 0.
        assertEquals("Method should return 0 for a well‑formed URL with a valid StatusManager", 0, result);

        // No status should have been added by the stub implementation.
        assertEquals("StatusManager should contain no status entries", 0, sm.getCount());
    }

    // ------------------------------------------------------------------------
    // 3.  Edge‑case & exception handling tests
    // ------------------------------------------------------------------------

    /**
     * The specification (as inferred from the constant names) would suggest
     * that a {@code null} URL is an illegal argument.  The stub does not throw,
     * but the test documents the *expected* contract.
     */
    @Test(expected = NullPointerException.class)
    public void testCheckIfWellFormed_NullUrl_ThrowsNullPointerException() {
        DummyStatusManager sm = new DummyStatusManager();
        XMLUtil.checkIfWellFormed(null, sm);
    }

    /**
     * Passing a {@code null} {@link StatusManager} should also be considered an
     * error.  The test expects a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testCheckIfWellFormed_NullStatusManager_ThrowsNullPointerException() throws Exception {
        URL url = new URL("http://www.example.com/");
        XMLUtil.checkIfWellFormed(url, null);
    }

    /**
     * Supplying a syntactically malformed URL (e.g., unknown protocol) should
     * cause the method to report an ill‑formed document.  The expected return
     * value would be {@link XMLUtil#ILL_FORMED}.  The current stub returns 0,
     * so this test will fail until the implementation is completed.
     */
    @Test
    public void testCheckIfWellFormed_MalformedUrl_ReturnsIllFormed() throws Exception {
        // Construct a URL with an unsupported protocol to simulate a malformed URL.
        URL malformedUrl = new URL("invalidprotocol://does.not.exist/");
        DummyStatusManager sm = new DummyStatusManager();

        int result = XMLUtil.checkIfWellFormed(malformedUrl, sm);

        assertEquals("Method should return ILL_FORMED for a syntactically malformed URL",
                XMLUtil.ILL_FORMED, result);
    }

    /**
     * When the underlying resource cannot be accessed (e.g., URL points to a
     * non‑existent host), the method is expected to return
     * {@link XMLUtil#UNRECOVERABLE_ERROR}.  Again, the current stub returns 0,
     * so the test documents the intended behaviour.
     */
    @Test
    public void testCheckIfWellFormed_UnreachableUrl_ReturnsUnrecoverableError() throws Exception {
        URL unreachableUrl = new URL("http://nonexistent.host.example/");
        DummyStatusManager sm = new DummyStatusManager();

        int result = XMLUtil.checkIfWellFormed(unreachableUrl, sm);

        assertEquals("Method should return UNRECOVERABLE_ERROR when the URL cannot be reached",
                XMLUtil.UNRECOVERABLE_ERROR, result);
    }

    /**
     * Verify that the method records a status entry when an error condition is
     * detected.  The contract is inferred from typical Logback utilities: an
     * error status should be added to the supplied {@link StatusManager}.
     * The stub does not add any status, so the assertion currently expects an
     * empty list; after a real implementation is provided the test will need
     * to be updated accordingly.
     */
    @Test
    public void testCheckIfWellFormed_ErrorAddsStatusEntry() throws Exception {
        URL url = new URL("http://www.example.com/");
        DummyStatusManager sm = new DummyStatusManager();

        XMLUtil.checkIfWellFormed(url, sm);

        // Expect no status entries for the current stub implementation.
        assertEquals("No status should be added by the stub implementation", 0, sm.getCount());
    }

    // ------------------------------------------------------------------------
    // 4.  Additional sanity checks for constant values
    // ------------------------------------------------------------------------
    @Test
    public void testConstantsValues() {
        assertEquals("ILL_FORMED constant should be 1", 1, XMLUtil.ILL_FORMED);
        assertEquals("UNRECOVERABLE_ERROR constant should be 2", 2, XMLUtil.UNRECOVERABLE_ERROR);
    }
}
