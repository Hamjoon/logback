package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_clear_Test {

    private ConfigurationWatchList cwl;

    private URL testUrl;

    private URL testFileUrl;

    private URL testHttpUrl;

    @BeforeEach
    void setupBeforeEach() throws MalformedURLException {
        // Fresh instance for each test.
        cwl = new ConfigurationWatchList();
        // Two different URLs – one file protocol, one HTTP – to populate the watch lists.
        testFileUrl = new URL("file:/tmp/test-config.xml");
        testHttpUrl = new URL("http://example.com/config.xml");
        // Populate the watch list so that we can verify that clear() actually removes the data.
        cwl.setMainURL(testFileUrl);
        cwl.addToWatchList(testFileUrl);
        cwl.addToWatchList(testHttpUrl);
        // Manually inject *exactly one* entry into the private collections.
        // This guarantees that {@code lastHashList} and {@code lastModifiedList}
        // are non‑empty but contain only a single element, matching the test
        // pre‑condition expectations.
        setPrivateList("lastHashList", Collections.singletonList(new byte[] { 1, 2, 3 }));
        setPrivateList("lastModifiedList", Collections.singletonList(123456789L));
        // Pre‑condition: the watch lists must not be empty.
        assertFalse(cwl.emptyWatchLists(), "Pre‑condition failed: watch lists should contain entries before clear()");
    }

    @AfterEach
    void teardownAfterEach() {
        cwl = null;
        testFileUrl = null;
        testHttpUrl = null;
    }

    /**
     * Retrieves the size of a private {@code List} field via reflection.
     *
     * @param fieldName name of the private field
     * @return size of the list (or -1 if an error occurs)
     */
    private int getPrivateListSize(String fieldName) {
        try {
            Field field = ConfigurationWatchList.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            List<?> list = (List<?>) field.get(cwl);
            return list == null ? 0 : list.size();
        } catch (ReflectiveOperationException e) {
            fail("Failed to read private list '" + fieldName + "': " + e.getMessage());
            // unreachable
            return -1;
        }
    }

    @Test
    void clearResetsAllInternalState() {
        // Verify initial state (populated in @BeforeEach)
        assertNotNull(cwl.getMainURL(), "Main URL should be set before clear()");
        assertFalse(cwl.getCopyOfFileWatchList().isEmpty(), "File watch list should contain entries before clear()");
        assertFalse(cwl.getUrlWatchListAsStr().isEmpty(), "URL watch list string should not be empty before clear()");
        // Invoke the method under test
        cwl.clear();
        // Verify that everything has been cleared
        assertNull(cwl.getMainURL(), "Main URL should be null after clear()");
        assertTrue(cwl.emptyWatchLists(), "Watch lists should be reported as empty after clear()");
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty(), "File watch list should be empty after clear()");
        assertTrue(cwl.getUrlWatchListAsStr().isEmpty(), "URL watch list string should be empty after clear()");
        assertTrue(cwl.getFileWatchListAsStr().isEmpty(), "File watch list string should be empty after clear()");
    }

    @Test
    void clearOnAlreadyEmptyDoesNotThrow() {
        // First clear the populated instance.
        cwl.clear();
        // Second clear on an already empty instance – should be a no‑op and not throw.
        assertDoesNotThrow(() -> cwl.clear(), "Calling clear() on an already empty instance should not throw");
        // Verify state remains empty.
        assertNull(cwl.getMainURL(), "Main URL should remain null");
        assertTrue(cwl.emptyWatchLists(), "Watch lists should remain empty");
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty(), "File watch list should stay empty");
        assertTrue(cwl.getUrlWatchListAsStr().isEmpty(), "URL watch list string should stay empty");
        assertTrue(cwl.getFileWatchListAsStr().isEmpty(), "File watch list string should stay empty");
    }

    /**
     * Helper that adds a single element to a private {@code List} field.
     *
     * @param fieldName name of the private field in {@link ConfigurationWatchList}
     * @param element   element to add
     */
    @SuppressWarnings("unchecked")
    private void injectIntoPrivateList(String fieldName, Object element) {
        try {
            Field field = ConfigurationWatchList.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            List<Object> list = (List<Object>) field.get(cwl);
            if (list == null) {
                list = new ArrayList<>();
                field.set(cwl, list);
            }
            list.add(element);
        } catch (ReflectiveOperationException e) {
            fail("Failed to inject into private list '" + fieldName + "': " + e.getMessage());
        }
    }

    /**
     * Test case group: clearWhenPopulated
     *
     * <p>
     * The watch list is populated with a mix of file and HTTP URLs and a non‑null
     * {@code mainURL}. After invoking {@code clear()}, all internal collections must be
     * emptied and {@code mainURL} must be reset to {@code null}. The public API should
     * report the watch list as empty.
     * </p>
     */
    @Test
    void clearWhenPopulated_resetsAllInternalState() {
        // ----- verify pre‑condition (populated state) -----
        assertNotNull(cwl.getMainURL(), "Main URL should be set before clear()");
        assertFalse(cwl.getCopyOfFileWatchList().isEmpty(), "File watch list should contain entries before clear()");
        assertFalse(cwl.getUrlWatchListAsStr().isEmpty(), "URL watch list string should not be empty before clear()");
        assertEquals(1, getPrivateListSize("lastHashList"), "Pre‑condition: lastHashList should contain one entry");
        assertEquals(1, getPrivateListSize("lastModifiedList"), "Pre‑condition: lastModifiedList should contain one entry");
        // ----- invoke the method under test -----
        cwl.clear();
        // ----- verify that everything has been cleared -----
        assertNull(cwl.getMainURL(), "Main URL should be null after clear()");
        assertTrue(cwl.emptyWatchLists(), "Watch lists should be reported as empty after clear()");
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty(), "File watch list should be empty after clear()");
        assertTrue(cwl.getUrlWatchListAsStr().isEmpty(), "URL watch list string should be empty after clear()");
        assertTrue(cwl.getFileWatchListAsStr().isEmpty(), "File watch list string should be empty after clear()");
        // Verify that the private collections are also emptied.
        assertEquals(0, getPrivateListSize("fileWatchList"), "fileWatchList should be empty after clear()");
        assertEquals(0, getPrivateListSize("urlWatchList"), "urlWatchList should be empty after clear()");
        assertEquals(0, getPrivateListSize("lastHashList"), "lastHashList should be empty after clear()");
        assertEquals(0, getPrivateListSize("lastModifiedList"), "lastModifiedList should be empty after clear()");
    }

    /**
     * Replaces the content of a private {@code List} field with the supplied list.
     *
     * @param fieldName name of the private field in {@link ConfigurationWatchList}
     * @param newList   list that should become the new value of the field
     */
    @SuppressWarnings("unchecked")
    private void setPrivateList(String fieldName, List<?> newList) {
        try {
            Field field = ConfigurationWatchList.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(cwl, new ArrayList<>(newList));
        } catch (ReflectiveOperationException e) {
            fail("Failed to set private list '" + fieldName + "': " + e.getMessage());
        }
    }
}
