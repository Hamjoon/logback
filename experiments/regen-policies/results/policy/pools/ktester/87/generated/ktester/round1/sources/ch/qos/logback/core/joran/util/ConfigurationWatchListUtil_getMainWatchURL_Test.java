package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_getMainWatchURL_Test {

    /**
     * Supplies the data for the parameterized test above.
     *
     * <p>Four distinct situations are covered:
     * <ul>
     *   <li>a watch list with a regular HTTPS URL</li>
     *   <li>a watch list whose main URL is {@code null}</li>
     *   <li>a watch list with a file URL that contains an encoded space</li>
     *   <li>verification that the exact URL object is returned (object identity)</li>
     * </ul>
     */
    private static Stream<Arguments> provideWatchListScenarios() throws Exception {
        // 1. Normal HTTPS URL
        Context ctx1 = mock(Context.class);
        ConfigurationWatchList wl1 = mock(ConfigurationWatchList.class);
        URL url1 = new URL("https://example.com/config.xml");
        when(wl1.getMainURL()).thenReturn(url1);
        // 2. Null main URL
        Context ctx2 = mock(Context.class);
        ConfigurationWatchList wl2 = mock(ConfigurationWatchList.class);
        when(wl2.getMainURL()).thenReturn(null);
        // 3. File URL with encoded space
        Context ctx3 = mock(Context.class);
        ConfigurationWatchList wl3 = mock(ConfigurationWatchList.class);
        URL url3 = new URL("file:///tmp/config%20file.xml");
        when(wl3.getMainURL()).thenReturn(url3);
        // 4. Same instance check
        Context ctx4 = mock(Context.class);
        ConfigurationWatchList wl4 = mock(ConfigurationWatchList.class);
        URL url4 = new URL("https://example.com/config.xml");
        when(wl4.getMainURL()).thenReturn(url4);
        return Stream.of(Arguments.of("WatchList with main URL", ctx1, wl1, url1, url1, false), Arguments.of("WatchList with null main URL", ctx2, wl2, null, null, false), Arguments.of("WatchList with encoded space file URL", ctx3, wl3, url3, url3, false), Arguments.of("WatchList returns same URL instance", ctx4, wl4, url4, url4, true));
    }

    @Test
    void whenConfigurationWatchListIsNull_thenReturnsNull() throws Exception {
        // given
        Context context = mock(Context.class);
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            // stub the static helper to return null
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(null);
            // ensure the method under test executes its real logic
            mocked.when(() -> ConfigurationWatchListUtil.getMainWatchURL(context)).thenCallRealMethod();
            // when
            URL result = ConfigurationWatchListUtil.getMainWatchURL(context);
            // then
            assertNull(result, "Expected null when ConfigurationWatchList is absent");
        }
    }

    @Test
    void whenConfigurationWatchListHasMainURL_thenReturnsThatURL() throws Exception {
        // given
        Context context = mock(Context.class);
        ConfigurationWatchList watchList = mock(ConfigurationWatchList.class);
        URL expectedUrl = new URL("http://example.com");
        when(watchList.getMainURL()).thenReturn(expectedUrl);
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            // stub the static helper to return our mocked watch list
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(watchList);
            // ensure the method under test executes its real logic
            mocked.when(() -> ConfigurationWatchListUtil.getMainWatchURL(context)).thenCallRealMethod();
            // when
            URL result = ConfigurationWatchListUtil.getMainWatchURL(context);
            // then
            assertNotNull(result, "Result should not be null when a main URL exists");
            assertEquals(expectedUrl, result, "Returned URL should be the one from ConfigurationWatchList");
        }
    }

    /* -------------------------------------------------------------
     *  Parameterized tests covering the normal “happy‑path” scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideWatchListScenarios")
    void whenWatchListPresent_thenReturnsExpectedURL(String description, Context context, ConfigurationWatchList watchList, URL watchListUrl, URL expectedUrl, boolean expectSameInstance) {
        // -----------------------------------------------------------------
        // given – static method getConfigurationWatchList is stubbed to return
        // the supplied watchList mock; the method under test is forced to call
        // its real implementation.
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(watchList);
            mocked.when(() -> ConfigurationWatchListUtil.getMainWatchURL(context)).thenCallRealMethod();
            // -----------------------------------------------------------------
            // when
            // -----------------------------------------------------------------
            URL result = ConfigurationWatchListUtil.getMainWatchURL(context);
            // -----------------------------------------------------------------
            // then – verify the contract for each scenario
            // -----------------------------------------------------------------
            if (expectedUrl == null) {
                assertNull(result, description);
            } else {
                if (expectSameInstance) {
                    assertSame(expectedUrl, result, description + " – expected the same URL instance");
                } else {
                    assertEquals(expectedUrl, result, description + " – expected equal URL");
                }
            }
        }
    }

    @Test
    void whenContextIsNull_thenThrowsNullPointerException() {
        // The method dereferences the context inside getConfigurationWatchList,
        // which should result in an NPE.
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.getMainWatchURL(null), "Passing a null Context must result in NullPointerException");
    }

    @Test
    void whenConfigurationWatchListTypeMismatch_thenThrowsClassCastException() {
        // given
        Context context = mock(Context.class);
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            // Simulate a ClassCastException inside getConfigurationWatchList
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenThrow(ClassCastException.class);
            mocked.when(() -> ConfigurationWatchListUtil.getMainWatchURL(context)).thenCallRealMethod();
            // when / then
            assertThrows(ClassCastException.class, () -> ConfigurationWatchListUtil.getMainWatchURL(context), "A ClassCastException should propagate when the stored object is not a ConfigurationWatchList");
        }
    }

    @Test
    void whenWatchListGetMainURLThrows_thenPropagatesIllegalStateException() {
        // given
        Context context = mock(Context.class);
        ConfigurationWatchList watchList = mock(ConfigurationWatchList.class);
        when(watchList.getMainURL()).thenThrow(new IllegalStateException("watch list cleared"));
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(watchList);
            mocked.when(() -> ConfigurationWatchListUtil.getMainWatchURL(context)).thenCallRealMethod();
            // when / then
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.getMainWatchURL(context), "IllegalStateException from watchList.getMainURL should propagate");
            assertEquals("watch list cleared", ex.getMessage());
        }
    }

    @Test
    void whenGetConfigurationWatchListThrows_thenPropagatesIllegalStateException() {
        // given
        Context context = mock(Context.class);
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            mocked.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenThrow(new IllegalStateException("corrupted context"));
            mocked.when(() -> ConfigurationWatchListUtil.getMainWatchURL(context)).thenCallRealMethod();
            // when / then
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.getMainWatchURL(context), "Exception from getConfigurationWatchList should propagate");
            assertEquals("corrupted context", ex.getMessage());
        }
    }
}