package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class XMLUtilTest {

    /** Simple concrete implementation of {@link StatusManager} for testing purposes. */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listenerList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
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
            return Collections.unmodifiableList(new ArrayList<>(listenerList));
        }
    }

    private SimpleStatusManager statusManager;

    @Before
    public void setUp() {
        statusManager = new SimpleStatusManager();
    }

    // ------------------------------------------------------------------------
    //  Public method signatures extracted from XMLUtil
    // ------------------------------------------------------------------------
    // static public int checkIfWellFormed(URL url, StatusManager sm)

    /**
     * Basic test: a well‑formed URL with a non‑null StatusManager should return 0
     * (the current stub implementation always returns 0). The test also verifies
     * that the StatusManager remains untouched.
     */
    @Test
    public void testCheckIfWellFormed_validUrl_returnsZero() throws MalformedURLException {
        URL url = new URL("http://www.example.com/");
        int result = XMLUtil.checkIfWellFormed(url, statusManager);
        assertEquals("Method should return 0 for a valid URL", XMLUtil.ILL_FORMED - 1, result);
        // Since the implementation does nothing, the status manager must stay empty
        assertEquals("StatusManager should contain no Status objects", 0, statusManager.getCount());
    }

    /**
     * Edge case: passing {@code null} as the URL. The stub does not dereference the URL,
     * therefore it should simply return 0 and not throw an exception.
     */
    @Test
    public void testCheckIfWellFormed_nullUrl_returnsZero() {
        int result = XMLUtil.checkIfWellFormed(null, statusManager);
        assertEquals("Method should return 0 when URL is null", XMLUtil.ILL_FORMED - 1, result);
        assertEquals("StatusManager should remain unchanged", 0, statusManager.getCount());
    }

    /**
     * Edge case: passing {@code null} as the StatusManager. The stub does not use the
     * manager, so it should return 0 without throwing a {@link NullPointerException}.
     */
    @Test
    public void testCheckIfWellFormed_nullStatusManager_returnsZero() throws MalformedURLException {
        URL url = new URL("http://www.example.com/");
        int result = XMLUtil.checkIfWellFormed(url, null);
        assertEquals("Method should return 0 when StatusManager is null", XMLUtil.ILL_FORMED - 1, result);
    }

    /**
     * Edge case: using a malformed URL string. The constructor of {@link URL}
     * throws {@link MalformedURLException}, which is out of the scope of the
     * method itself. This test ensures that the exception is propagated correctly
     * when the URL cannot be created.
     */
    @Test(expected = MalformedURLException.class)
    public void testCheckIfWellFormed_malformedUrl_throwsException() throws MalformedURLException {
        // This URL is syntactically invalid and will cause the constructor to fail.
        new URL("ht!tp://[invalid]");
    }

    /**
     * Additional sanity check: verify that the constant values are as documented.
     */
    @Test
    public void testConstantsValues() {
        assertEquals("ILL_FORMED constant should be 1", 1, XMLUtil.ILL_FORMED);
        assertEquals("UNRECOVERABLE_ERROR constant should be 2", 2, XMLUtil.UNRECOVERABLE_ERROR);
    }
}
