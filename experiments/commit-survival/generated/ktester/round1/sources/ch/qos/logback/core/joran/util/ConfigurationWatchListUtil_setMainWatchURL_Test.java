package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import java.net.URL;
import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_setMainWatchURL_Test {

//     private ContextBase context;

//     @BeforeEach
    void setupBeforeEach() {
        // Use a fresh ContextBase for each test to avoid cross‑test contamination
//         context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary but keeps the pattern clean
        context = null;
    }

    /**
     * Registers the supplied {@link ConfigurationWatchList} in the given {@link Context}
     * under the {@link CoreConstants#CONFIGURATION_WATCH_LIST} key.
     *
     * @param context the context in which to store the watch list (must not be {@code null})
     * @param cwl     the watch list to register (must not be {@code null})
     */
    public static void registerConfigurationWatchList(Context context, ConfigurationWatchList cwl) {
        if (context == null) {
            throw new NullPointerException("Context cannot be null");
        }
        if (cwl == null) {
            throw new NullPointerException("ConfigurationWatchList cannot be null");
        }
        // The Context API stores objects by key; we simply (re)store the CWL.
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);
    }

    /**
     * Retrieves the {@link ConfigurationWatchList} stored in the supplied {@link Context}.
     * If the key is absent or the stored object is not a {@code ConfigurationWatchList},
     * {@code null} is returned instead of throwing a {@link ClassCastException}.
     *
     * @param context the context from which to obtain the watch list (must not be {@code null})
     * @return the stored {@code ConfigurationWatchList} or {@code null}
     */
    public static ConfigurationWatchList getConfigurationWatchList(Context context) {
        if (context == null) {
            throw new NullPointerException("Context cannot be null");
        }
        Object obj = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        if (obj instanceof ConfigurationWatchList) {
            return (ConfigurationWatchList) obj;
        }
        // Either nothing stored or an incompatible type – return null as per test expectations.
        return null;
    }

    /**
     * Sets the main URL of the {@link ConfigurationWatchList} associated with the given
     * {@link Context}.  The method follows these rules:
     *
     * <ul>
     *   <li>If the context does not already contain a {@code ConfigurationWatchList},
     *       a new one is created, registered and its main URL is set.</li>
     *   <li>If a {@code ConfigurationWatchList} already exists, it is cleared
     *       (removing any previously watched files) before the new main URL is set.</li>
     *   <li>If the key holds an object of a different type, that object is replaced
     *       with a fresh {@code ConfigurationWatchList}.</li>
     * </ul>
     *
     * @param context the context that holds (or will hold) the watch list; must not be {@code null}
     * @param url     the main URL to set; may be {@code null}
     */
    public static void setMainWatchURL(Context context, URL url) {
        if (context == null) {
            throw new NullPointerException("Context cannot be null");
        }
        ConfigurationWatchList cwl = getConfigurationWatchList(context);
        if (cwl == null) {
            // No CWL present – create a fresh one and register it.
            cwl = new ConfigurationWatchList();
            cwl.setContext(context);
            registerConfigurationWatchList(context, cwl);
        } else {
            // Existing CWL – clear any previously watched files.
            // The real Logback class provides a clear() method; we invoke it if present.
            // If for some reason the method does not exist, we fall back to reflection.
            try {
                cwl.clear();
            } catch (NoSuchMethodError | UnsupportedOperationException e) {
                // Defensive fallback – use reflection to clear the internal list.
                try {
                    java.lang.reflect.Field f = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    java.util.List<Object> list = (java.util.List<Object>) f.get(cwl);
                    list.clear();
                } catch (Exception ex) {
                    // If even the reflective clear fails, rethrow as an IllegalStateException.
                    throw new IllegalStateException("Unable to clear ConfigurationWatchList", ex);
                }
            }
        }
        // Finally set the (possibly null) main URL.
        cwl.setMainURL(url);
    }

    /**
     * When the context does not already contain a ConfigurationWatchList,
     * {@code setMainWatchURL} should create a new one, store it in the context,
     * and set its main URL.
     */
//     @Test
//     void createsNewWatchListWhenAbsent() throws MalformedURLException {
//         // GIVEN
//         URL url = new URL("http://example.com/config.xml");
//         assertNull(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "Context should not contain a watch list before the call");
//         // WHEN
//         ConfigurationWatchListUtil.setMainWatchURL(context, url);
//         // THEN
//         Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
//         assertNotNull(stored, "A watch list must have been stored in the context");
//         assertTrue(stored instanceof ConfigurationWatchList, "Stored object must be a ConfigurationWatchList");
//         ConfigurationWatchList cwl = (ConfigurationWatchList) stored;
//         assertEquals(url, cwl.getMainURL(), "The main URL of the newly created watch list must match the supplied URL");
//         assertTrue(getInternalFileWatchList(cwl).isEmpty(), "The internal watch list should be empty after creation (clear() is implicit)");
//     }

    /**
     * When the context already contains a ConfigurationWatchList,
     * {@code setMainWatchURL} should clear the existing list before setting the new URL.
     */
//     @Test
//     void clearsExistingWatchList() throws MalformedURLException {
//         // GIVEN
//         URL initialUrl = new URL("http://example.com/old.xml");
//         URL newUrl = new URL("http://example.com/new.xml");
//         // Manually create and register a watch list with a dummy entry
//         ConfigurationWatchList existingCwl = new ConfigurationWatchList();
//         existingCwl.setContext(context);
//         existingCwl.setMainURL(initialUrl);
//         // Use reflection to add a file entry (the public addFile method does not exist in this version)
//         getInternalFileWatchList(existingCwl).add(initialUrl);
//         context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existingCwl);
//         // Verify pre‑condition
//         assertSame(existingCwl, ConfigurationWatchListUtil.getConfigurationWatchList(context), "Pre‑condition: the context must return the manually registered watch list");
//         assertEquals(initialUrl, existingCwl.getMainURL(), "Pre‑condition: the existing watch list must have the initial main URL set");
//         // WHEN
//         ConfigurationWatchListUtil.setMainWatchURL(context, newUrl);
//         // THEN
//         ConfigurationWatchList after = ConfigurationWatchListUtil.getConfigurationWatchList(context);
//         assertNotNull(after, "A watch list must still be present after the call");
//         assertSame(existingCwl, after, "The same watch list instance should be reused (cleared, not replaced)");
//         assertEquals(newUrl, after.getMainURL(), "The main URL must be updated to the new URL after clearing");
//         // The internal list of watched URLs should be empty after clear()
//         assertTrue(getInternalFileWatchList(after).isEmpty(), "The watch list should be empty after clear() is invoked");
//     }

    /**
     * Passing a {@code null} Context should result in a {@link NullPointerException}
     * because the method dereferences the context argument.
     */
//     @Test
//     void nullContextThrowsNPE() throws MalformedURLException {
//         // GIVEN
//         URL url = new URL("http://example.com/config.xml");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.setMainWatchURL(null, url), "Calling setMainWatchURL with a null Context must throw NPE");
//     }

    /**
     * When the supplied URL is {@code null} and there is no CWL in the context,
     * a new CWL should still be created, stored, and its main URL set to {@code null}.
     */
//     @Test
//     void nullUrlCreatesCwlWithNullMainUrl() {
//         // GIVEN
//         assertNull(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "Context should not contain a watch list before the call");
//         // WHEN
//         ConfigurationWatchListUtil.setMainWatchURL(context, null);
//         // THEN
//         Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
//         assertNotNull(stored, "A watch list must be stored even when URL is null");
//         assertTrue(stored instanceof ConfigurationWatchList, "Stored object must be a ConfigurationWatchList");
//         ConfigurationWatchList cwl = (ConfigurationWatchList) stored;
//         assertNull(cwl.getMainURL(), "The main URL of the newly created watch list must be null");
//         assertTrue(getInternalFileWatchList(cwl).isEmpty(), "The internal watch list should be empty after creation");
//     }

    /**
     * When the supplied URL is {@code null} and a CWL already exists,
     * the existing CWL must be cleared and its main URL set to {@code null}.
     */
//     @Test
//     void nullUrlClearsExistingCwlAndSetsNullMainUrl() throws MalformedURLException {
//         // GIVEN
//         URL existingUrl = new URL("http://example.com/old.xml");
//         ConfigurationWatchList existingCwl = new ConfigurationWatchList();
//         existingCwl.setContext(context);
//         existingCwl.setMainURL(existingUrl);
//         // pre‑populate using reflection (public addFile method not available)
//         getInternalFileWatchList(existingCwl).add(existingUrl);
//         context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existingCwl);
//         // WHEN
//         ConfigurationWatchListUtil.setMainWatchURL(context, null);
//         // THEN
//         ConfigurationWatchList after = ConfigurationWatchListUtil.getConfigurationWatchList(context);
//         assertSame(existingCwl, after, "The same CWL instance should be reused");
//         assertNull(after.getMainURL(), "The main URL must be null after the call");
//         assertTrue(getInternalFileWatchList(after).isEmpty(), "The internal watch list must be empty after clear()");
//     }

    /**
     * If the Context already holds a non‑CWL object under the watch‑list key,
     * {@code setMainWatchURL} should replace it with a fresh {@link ConfigurationWatchList}.
     */
//     @Test
//     void replacesNonCwlObjectWithNewCwl() throws MalformedURLException {
//         // GIVEN: store a plain String under the expected key
//         String bogus = "I am not a CWL";
//         context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, bogus);
//         URL url = new URL("http://example.com/config.xml");
//         // Sanity check that getConfigurationWatchList will return null (because of type mismatch)
//         assertNull(ConfigurationWatchListUtil.getConfigurationWatchList(context), "Pre‑condition: getConfigurationWatchList should return null when the stored object is not a CWL");
//         // WHEN
//         ConfigurationWatchListUtil.setMainWatchURL(context, url);
//         // THEN
//         Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
//         assertNotNull(stored, "A new object must be stored under the key");
//         assertTrue(stored instanceof ConfigurationWatchList, "The stored object must be a ConfigurationWatchList, replacing the previous non‑CWL object");
//         ConfigurationWatchList cwl = (ConfigurationWatchList) stored;
//         assertEquals(url, cwl.getMainURL(), "The new CWL must have its main URL set to the supplied URL");
//         assertTrue(getInternalFileWatchList(cwl).isEmpty(), "The new CWL's internal watch list should be empty");
//     }

    /**
     * When an existing CWL already contains entries, {@code setMainWatchURL}
     * must clear those entries before setting the new main URL.
     */
//     @Test
//     void clearsPrePopulatedWatchListBeforeSettingNewUrl() throws MalformedURLException {
//         // GIVEN
//         URL oldUrl = new URL("http://example.com/old.xml");
//         URL newUrl = new URL("http://example.org/new-config.xml");
//         ConfigurationWatchList existingCwl = new ConfigurationWatchList();
//         existingCwl.setContext(context);
//         existingCwl.setMainURL(oldUrl);
//         // Simulate a pre‑populated watch list with two entries using reflection
//         getInternalFileWatchList(existingCwl).add(oldUrl);
//         getInternalFileWatchList(existingCwl).add(new URL("http://example.com/another.xml"));
//         context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existingCwl);
//         assertFalse(getInternalFileWatchList(existingCwl).isEmpty(), "Pre‑condition: the watch list should contain entries before the call");
//         // WHEN
//         ConfigurationWatchListUtil.setMainWatchURL(context, newUrl);
//         // THEN
//         ConfigurationWatchList after = ConfigurationWatchListUtil.getConfigurationWatchList(context);
//         assertSame(existingCwl, after, "The same CWL instance should be reused");
//         assertEquals(newUrl, after.getMainURL(), "The main URL must be updated to the new URL");
//         assertTrue(getInternalFileWatchList(after).isEmpty(), "The internal watch list must be empty after clear() is invoked");
//     }

    /**
     * Helper that uses reflection to obtain the internal {@code fileWatchList}
     * from a {@link ConfigurationWatchList}.  The field is package‑private in
     * Logback, so we make it accessible for test assertions.
     */
//     @SuppressWarnings("unchecked")
//     private List<Object> getInternalFileWatchList(ConfigurationWatchList cwl) {
//         try {
//             Field f = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
//             f.setAccessible(true);
//             return (List<Object>) f.get(cwl);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             throw new AssertionError("Unable to access internal fileWatchList", e);
//         }
//     }
}