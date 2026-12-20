package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class XMLUtilTest {

    /** Simple concrete implementation of {@link StatusManager} used only for testing. */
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

    private SimpleStatusManager statusManager;
    private URL validUrl;

    @Before
    public void setUp() throws Exception {
        statusManager = new SimpleStatusManager();
        validUrl = new URL("http://example.com/");
    }

    /**
     * Public method under test:
     * <pre>
     * static public int checkIfWellFormed(URL url, StatusManager sm)
     * </pre>
     * The current implementation always returns 0. This test verifies the
     * nominal behaviour with non‑null arguments.
     */
    @Test
    public void testCheckIfWellFormedReturnsZero() {
        int result = XMLUtil.checkIfWellFormed(validUrl, statusManager);
        assertThat("Method should return 0 for a well‑formed XML (stub implementation)", result, is(0));
        // The method does not interact with the StatusManager; ensure it stays empty.
        assertTrue("Status list should remain empty", statusManager.getCopyOfStatusList().isEmpty());
    }

    /**
     * Edge case: passing {@code null} as the URL should result in a
     * {@link NullPointerException} because the method dereferences the URL.
     */
    @Test(expected = NullPointerException.class)
    public void testCheckIfWellFormedNullUrlThrowsNPE() {
        XMLUtil.checkIfWellFormed(null, statusManager);
    }

    /**
     * Edge case: passing {@code null} as the {@link StatusManager} should also
     * result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testCheckIfWellFormedNullStatusManagerThrowsNPE() {
        XMLUtil.checkIfWellFormed(validUrl, null);
    }

    /**
     * Verify that the method never adds a {@link Status} to the supplied
     * {@link StatusManager}, irrespective of the input values.
     */
    @Test
    public void testCheckIfWellFormedDoesNotAddStatus() {
        // invoke with valid arguments
        XMLUtil.checkIfWellFormed(validUrl, statusManager);
        assertThat("No status should have been added after a normal call", statusManager.getCount(), is(0));

        // invoke with a different (but still syntactically correct) URL
        try {
            URL fileUrl = new URL("file:/tmp/dummy.xml");
            XMLUtil.checkIfWellFormed(fileUrl, statusManager);
        } catch (Exception ignored) {
            // URL construction may fail on some platforms; the purpose is only to call the method.
        }
        assertThat("No status should have been added after a second call", statusManager.getCount(), is(0));
    }

    /**
     * Verify that the constant values are as defined in the source.
     */
    @Test
    public void testConstantValues() {
        assertThat(XMLUtil.ILL_FORMED, is(1));
        assertThat(XMLUtil.UNRECOVERABLE_ERROR, is(2));
    }
}
