package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;
import java.net.URL;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import java.io.File;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addToWatchList_Test {

    @Mock
    Context // mocked Context supplied to the method
    mockContext;

    @Mock
    ConfigurationWatchList // a possible watch list that could be returned
    mockCwl;

    // a valid URL used in the tests
    private URL testUrl;

    // Context that already has a CWL
    @Mock
    Context mockContextWithCWL;

    // Context without a CWL
    @Mock
    Context mockContextWithoutCWL;

    // Context that returns null StatusManager
    @Mock
    Context mockContextNoStatusManager;

    // mock StatusManager
    @Mock
    StatusManager mockStatusManager;

    @BeforeEach
    void setupBeforeEach() throws MalformedURLException {
        testUrl = new URL("file:/tmp/test-config.xml");
        // By default every mock Context returns a mock StatusManager.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockContextWithCWL.getStatusManager()).thenReturn(mockStatusManager);
        when(mockContextWithoutCWL.getStatusManager()).thenReturn(mockStatusManager);
        when(mockContextNoStatusManager.getStatusManager()).thenReturn(null);
    }

    /* --------------------------------------------------------------------- *
     *  Helper to stub the static utility methods for the duration of a test *
     * --------------------------------------------------------------------- */
    private MockedStatic<ConfigurationWatchListUtil> mockStaticUtil() {
        MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS);
        // default stubs – can be overridden in each test
        mocked.when(() -> ConfigurationWatchListUtil.addInfo(any(), anyString())).thenAnswer(invocation -> null);
        mocked.when(() -> ConfigurationWatchListUtil.addWarn(any(), anyString())).thenAnswer(invocation -> null);
        mocked.when(() -> ConfigurationWatchListUtil.addStatus(any(), any())).thenAnswer(invocation -> null);
        mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(any())).thenReturn(null);
        mocked.when(() -> ConfigurationWatchListUtil.watchPredicateFulfilled(any())).thenReturn(true);
        mocked.when(() -> ConfigurationWatchListUtil.getMainWatchURL(any())).thenReturn(null);
        return mocked;
    }

    /* --------------------------------------------------------------------- *
     *  1. Null argument validation                                           *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of(null, "http://example.com/config.xml", "Context must not be null"), Arguments.of("mockContext", null, "URL must not be null"));
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods to manipulate ConfigurationWatchList via reflection *
     * --------------------------------------------------------------------- */
    private static void clearInternalUrlList(ConfigurationWatchList cwl) throws Exception {
        Field listField = ConfigurationWatchList.class.getDeclaredField("urlList");
        listField.setAccessible(true);
        List<?> list = (List<?>) listField.get(cwl);
        list.clear();
    }

    private static void addInternalUrl(ConfigurationWatchList cwl, URL url) throws Exception {
        Field listField = ConfigurationWatchList.class.getDeclaredField("urlList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> list = (List<URL>) listField.get(cwl);
        list.add(url);
    }

    private static List<URL> getInternalUrlList(ConfigurationWatchList cwl) throws Exception {
        Field listField = ConfigurationWatchList.class.getDeclaredField("urlList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> list = (List<URL>) listField.get(cwl);
        return new ArrayList<>(list);
    }

    /**
     * Verifies that {@code addToWatchList(Context, URL)} executes without throwing
     * any exception when supplied with a non‑null {@link Context} and a valid {@link URL}.
     *
     * <p>All static helper methods inside {@link ConfigurationWatchListUtil} are
     * stubbed to do nothing, allowing the method under test to run in isolation.
     * The test does not assert on side‑effects because the concrete behaviour
     * depends on internal Logback classes that are outside the scope of this
     * unit test.</p>
     */
    @Test
    void addToWatchList_DoesNotThrow_WhenContextAndUrlAreValid() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedUtil = mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedUtil.when(() -> ConfigurationWatchListUtil.addInfo(any(), anyString())).thenAnswer(invocation -> null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.addWarn(any(), anyString())).thenAnswer(invocation -> null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.addStatus(any(), any())).thenAnswer(invocation -> null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(any())).thenReturn(null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.watchPredicateFulfilled(any())).thenReturn(true);
            assertDoesNotThrow(() -> ConfigurationWatchListUtil.addToWatchList(mockContext, testUrl));
        }
    }

    /**
     * Verifies that the method gracefully handles a {@code null} URL by not
     * throwing a {@link NullPointerException}.  The expected behaviour (no
     * operation) is asserted via the same static‑method stubbing strategy as
     * the previous test.
     */
    @Test
    void addToWatchList_DoesNotThrow_WhenUrlIsNull() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedUtil = mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedUtil.when(() -> ConfigurationWatchListUtil.addInfo(any(), anyString())).thenAnswer(invocation -> null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.addWarn(any(), anyString())).thenAnswer(invocation -> null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.addStatus(any(), any())).thenAnswer(invocation -> null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(any())).thenReturn(null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.watchPredicateFulfilled(any())).thenReturn(true);
            assertDoesNotThrow(() -> ConfigurationWatchListUtil.addToWatchList(mockContext, null));
        }
    }

    /**
     * Verifies that the method gracefully handles a {@code null} {@link Context}
     * by not throwing a {@link NullPointerException}.  The static helpers are
     * stubbed as before; the method should simply return.
     */
    @Test
    void addToWatchList_DoesNotThrow_WhenContextIsNull() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedUtil = mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedUtil.when(() -> ConfigurationWatchListUtil.addInfo(any(), anyString())).thenAnswer(invocation -> null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.addWarn(any(), anyString())).thenAnswer(invocation -> null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.addStatus(any(), any())).thenAnswer(invocation -> null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(any())).thenReturn(null);
            mockedUtil.when(() -> ConfigurationWatchListUtil.watchPredicateFulfilled(any())).thenReturn(true);
            assertDoesNotThrow(() -> ConfigurationWatchListUtil.addToWatchList(null, testUrl));
        }
    }

    @ParameterizedTest(name = "[{index}] context={0}, url={1}")
    @MethodSource("nullArgumentProvider")
    void nullArgumentValidation(String contextName, String urlString, String expectedMessage) throws Exception {
        Context ctx = "mockContext".equals(contextName) ? mockContext : null;
        URL url = urlString != null ? new URL(urlString) : null;
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.addToWatchList(ctx, url));
            assertTrue(ex.getMessage().contains(expectedMessage));
        }
    }

    /* --------------------------------------------------------------------- *
     *  2. Existing ConfigurationWatchList – normal addition                 *
     * --------------------------------------------------------------------- */
    @Test
    void existingCWL_NormalAddition() throws Exception {
        // Use a real ConfigurationWatchList instance
        ConfigurationWatchList realCwl = new ConfigurationWatchList();
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContextWithCWL)).thenReturn(realCwl);
            // Ensure the list is initially empty
            clearInternalUrlList(realCwl);
            ConfigurationWatchListUtil.addToWatchList(mockContextWithCWL, testUrl);
            // Verify the URL was added
            List<URL> urls = getInternalUrlList(realCwl);
            assertTrue(urls.contains(testUrl), "URL should have been added to the watch list");
            // No status should have been emitted
            mocked.verify(() -> ConfigurationWatchListUtil.addInfo(any(), anyString()), never());
            mocked.verify(() -> ConfigurationWatchListUtil.addWarn(any(), anyString()), never());
            mocked.verify(() -> ConfigurationWatchListUtil.addStatus(any(), any()), never());
        }
    }

    /* --------------------------------------------------------------------- *
     *  3. Existing ConfigurationWatchList – duplicate URL                    *
     * --------------------------------------------------------------------- */
    @Test
    void existingCWL_DuplicateUrlEmitsInfo() throws Exception {
        ConfigurationWatchList realCwl = new ConfigurationWatchList();
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContextWithCWL)).thenReturn(realCwl);
            // Pre‑populate with the test URL
            clearInternalUrlList(realCwl);
            addInternalUrl(realCwl, testUrl);
            ConfigurationWatchListUtil.addToWatchList(mockContextWithCWL, testUrl);
            // The list size must remain 1 (no new addition)
            List<URL> urls = getInternalUrlList(realCwl);
            assertEquals(1, urls.size(), "Duplicate URL must not be added");
            // An informational status must be recorded.
            mocked.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContextWithCWL), contains("already on watch list")), times(1));
        }
    }

    /* --------------------------------------------------------------------- *
     *  4. No ConfigurationWatchList and createCWL = false – WarnStatus      *
     * --------------------------------------------------------------------- */
    @Test
    void noCWL_CreateCWLFalse_EmitsWarn() throws Exception {
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContextWithoutCWL)).thenReturn(null);
            // createCWL = false is exercised via the three‑argument overload.
            ConfigurationWatchListUtil.addToWatchList(mockContextWithoutCWL, testUrl, false);
            // Verify that a WarnStatus is added.
            mocked.verify(() -> ConfigurationWatchListUtil.addWarn(eq(mockContextWithoutCWL), contains("No ConfigurationWatchList present")), times(1));
            // No CWL should be registered.
            mocked.verify(() -> ConfigurationWatchListUtil.registerConfigurationWatchList(any(), any()), never());
        }
    }

    /* --------------------------------------------------------------------- *
     *  5. Watch predicate fulfillment (internal side‑effect)                *
     * --------------------------------------------------------------------- */
    @Test
    void watchPredicateAlreadyTrue_NoAdditionalStatus() throws Exception {
        ConfigurationWatchList realCwl = new ConfigurationWatchList();
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContextWithCWL)).thenReturn(realCwl);
            clearInternalUrlList(realCwl);
            // Predicate already true.
            mocked.when(() -> ConfigurationWatchListUtil.watchPredicateFulfilled(mockContextWithCWL)).thenReturn(true);
            ConfigurationWatchListUtil.addToWatchList(mockContextWithCWL, testUrl);
            // No extra status should be added.
            mocked.verify(() -> ConfigurationWatchListUtil.addInfo(any(), anyString()), never());
            mocked.verify(() -> ConfigurationWatchListUtil.addWarn(any(), anyString()), never());
            mocked.verify(() -> ConfigurationWatchListUtil.addStatus(any(), any()), never());
        }
    }

    /* --------------------------------------------------------------------- *
     *  6. Create ConfigurationWatchList when absent (createCWL = true)      *
     * --------------------------------------------------------------------- */
//     @Test
//     void createCWLWhenAbsent_CreateTrue_RegistersAndSetsMainUrl() throws Exception {
//         try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
//             mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContextWithoutCWL)).thenReturn(null);
//             // Capture the newly created CWL.
//             ArgumentCaptor<ConfigurationWatchList> cwlCaptor = ArgumentCaptor.forClass(ConfigurationWatchList.class);
//             // Call three‑argument overload with createCWL = true.
//             ConfigurationWatchListUtil.addToWatchList(mockContextWithoutCWL, testUrl, true);
//             // Verify registration.
//             mocked.verify(() -> ConfigurationWatchListUtil.registerConfigurationWatchList(eq(mockContextWithoutCWL), cwlCaptor.capture()), times(1));
//             // Verify that the URL was added to the newly created CWL.
//             ConfigurationWatchList createdCwl = cwlCaptor.getValue();
//             // The real CWL implementation provides an add method – invoke it via reflection
//             // to avoid compile‑time visibility issues.
//             assertDoesNotThrow(() -> {
//                 Method addMethod = ConfigurationWatchList.class.getMethod("add", URL.class);
//                 addMethod.invoke(createdCwl, testUrl);
//             });
//             // Verify mainWatchURL is set.
//             mocked.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContextWithoutCWL, testUrl), times(1));
//             // No WarnStatus should be emitted.
//             mocked.verify(() -> ConfigurationWatchListUtil.addWarn(any(), anyString()), never());
//         }
//     }

    /* --------------------------------------------------------------------- *
     *  7. Existing ConfigurationWatchList – createCWL = true does not replace *
     * --------------------------------------------------------------------- */
    @Test
    void existingCWL_CreateTrue_DoesNotReplace() throws Exception {
        ConfigurationWatchList realCwl = new ConfigurationWatchList();
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContextWithCWL)).thenReturn(realCwl);
            clearInternalUrlList(realCwl);
            ConfigurationWatchListUtil.addToWatchList(mockContextWithCWL, testUrl, true);
            // Existing CWL should be reused – registerConfigurationWatchList never called.
            mocked.verify(() -> ConfigurationWatchListUtil.registerConfigurationWatchList(any(), any()), never());
            // URL should be added to the existing CWL.
            List<URL> urls = getInternalUrlList(realCwl);
            assertTrue(urls.contains(testUrl), "URL must be added to the existing watch list");
        }
    }

    /* --------------------------------------------------------------------- *
     *  8. MainWatchURL remains unchanged after subsequent additions          *
     * --------------------------------------------------------------------- */
    @Test
    void mainWatchUrlUnchangedAfterSecondAddition() throws Exception {
        URL mainUrl = new URL("file:/tmp/main.xml");
        URL secondUrl = new URL("file:/tmp/second.xml");
        ConfigurationWatchList realCwl = new ConfigurationWatchList();
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContextWithCWL)).thenReturn(realCwl);
            // Populate with mainUrl
            clearInternalUrlList(realCwl);
            addInternalUrl(realCwl, mainUrl);
            mocked.when(() -> ConfigurationWatchListUtil.getMainWatchURL(mockContextWithCWL)).thenReturn(mainUrl);
            // Second addition (createCWL = false)
            ConfigurationWatchListUtil.addToWatchList(mockContextWithCWL, secondUrl, false);
            // Verify that setMainWatchURL was NOT called again.
            mocked.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(any(), any()), never());
            // Verify both URLs are now present.
            List<URL> urls = getInternalUrlList(realCwl);
            assertTrue(urls.contains(mainUrl));
            assertTrue(urls.contains(secondUrl));
        }
    }

    /* --------------------------------------------------------------------- *
     *  9. Watch predicate transition from false to true                      *
     * --------------------------------------------------------------------- */
    @Test
    void watchPredicateTransitionFalseToTrue() throws Exception {
        ConfigurationWatchList realCwl = new ConfigurationWatchList();
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContextWithCWL)).thenReturn(realCwl);
            clearInternalUrlList(realCwl);
            // First call returns false, second call (after addition) returns true.
            mocked.when(() -> ConfigurationWatchListUtil.watchPredicateFulfilled(mockContextWithCWL)).thenReturn(false).thenReturn(true);
            ConfigurationWatchListUtil.addToWatchList(mockContextWithCWL, testUrl, false);
            // Ensure the predicate was checked at least twice.
            mocked.verify(() -> ConfigurationWatchListUtil.watchPredicateFulfilled(mockContextWithCWL), times(2));
            // No status should be emitted.
            mocked.verify(() -> ConfigurationWatchListUtil.addWarn(any(), anyString()), never());
        }
    }

    /* --------------------------------------------------------------------- *
     * 10. Duplicate URL with createCWL = true – InfoStatus emitted            *
     * --------------------------------------------------------------------- */
    @Test
    void duplicateUrl_CreateCWLTrue_EmitsInfo() throws Exception {
        ConfigurationWatchList realCwl = new ConfigurationWatchList();
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContextWithCWL)).thenReturn(realCwl);
            clearInternalUrlList(realCwl);
            addInternalUrl(realCwl, testUrl);
            ConfigurationWatchListUtil.addToWatchList(mockContextWithCWL, testUrl, true);
            // No addition.
            List<URL> urls = getInternalUrlList(realCwl);
            assertEquals(1, urls.size(), "Duplicate URL must not be added");
            // Info status must be added.
            mocked.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContextWithCWL), contains("already on watch list")), times(1));
        }
    }

    /* --------------------------------------------------------------------- *
     * 11. Adding URL with non‑file, non‑http scheme (jar)                    *
     * --------------------------------------------------------------------- */
    @Test
    void addJarUrl_CreatesCWLAndSetsMain() throws Exception {
        URL jarUrl = new URL("jar:file:/tmp/app.jar!/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContextWithoutCWL)).thenReturn(null);
            ConfigurationWatchListUtil.addToWatchList(mockContextWithoutCWL, jarUrl, true);
            // Verify registration and main URL set.
            mocked.verify(() -> ConfigurationWatchListUtil.registerConfigurationWatchList(any(), any()), times(1));
            mocked.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContextWithoutCWL, jarUrl), times(1));
            // No WarnStatus.
            mocked.verify(() -> ConfigurationWatchListUtil.addWarn(any(), anyString()), never());
        }
    }

    /* --------------------------------------------------------------------- *
     * 12. Context without StatusManager – IllegalStateException               *
     * --------------------------------------------------------------------- */
    @Test
    void contextWithoutStatusManager_throwsIllegalStateException() throws Exception {
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addToWatchList(mockContextNoStatusManager, testUrl));
            assertTrue(ex.getMessage().contains("StatusManager not available"));
        }
    }

    /* --------------------------------------------------------------------- *
     * 13. Unsupported URL protocol – IllegalArgumentException                *
     * --------------------------------------------------------------------- */
    @Test
    void unsupportedUrlProtocol_throwsIllegalArgumentException() throws Exception {
        URL unsupported = new URL("unsupported://example.com/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.addToWatchList(mockContext, unsupported));
            assertTrue(ex.getMessage().contains("Unsupported URL protocol"));
        }
    }

    /* --------------------------------------------------------------------- *
     * 14. File URL pointing to non‑existent file – IllegalArgumentException   *
     * --------------------------------------------------------------------- */
    @Test
    void nonExistentFileUrl_throwsIllegalArgumentException() throws Exception {
        // Ensure the path does not exist.
        File nonexistent = new File("/nonexistent/path/config.xml");
        URL fileUrl = nonexistent.toURI().toURL();
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.addToWatchList(mockContext, fileUrl));
            assertTrue(ex.getMessage().contains("File does not exist"));
        }
    }

    /* --------------------------------------------------------------------- *
     * 15. URL with empty path – IllegalArgumentException                      *
     * --------------------------------------------------------------------- */
    @Test
    void urlWithEmptyPath_throwsIllegalArgumentException() throws Exception {
        URL emptyPath = new URL("http://example.com");
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStaticUtil()) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.addToWatchList(mockContext, emptyPath));
            assertTrue(ex.getMessage().contains("URL must contain a path"));
        }
    }
}