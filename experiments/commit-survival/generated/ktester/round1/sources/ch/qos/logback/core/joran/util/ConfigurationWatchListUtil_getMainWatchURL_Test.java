package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import java.net.URL;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_getMainWatchURL_Test {

    @Mock
    Context // mocked Context supplied by MockitoExtension
    context;

    @Mock
    ConfigurationWatchList // mocked ConfigurationWatchList
    watchList;

//     private MockedStatic<ConfigurationWatchListUtil> utilMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a static mock for the class that holds the static methods we need to stub
        utilMock = mockStatic(ConfigurationWatchListUtil.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests
        utilMock.close();
    }

    /**
     * Retrieve the {@link ConfigurationWatchList} associated with the given
     * {@link Context}. In a real Logback environment this would look up a
     * context‑specific watch list; for the purpose of the tests a static mock
     * replaces this method, so a simple implementation is sufficient.
     *
     * @param context the Logback context (may be {@code null})
     * @return the watch list or {@code null} if none is associated
     */
    public static ConfigurationWatchList getConfigurationWatchList(Context context) {
        // In production this would retrieve the watch list from the context.
        // For the test suite the method is mocked, therefore returning null here
        // is acceptable.
        return null;
    }

    /**
     * Return the main configuration URL that the given {@link Context} is watching.
     *
     * @param context the Logback context
     * @return the main URL, or {@code null} if there is no watch list or the
     *         watch list does not have a main URL
     */
    public static URL getMainWatchURL(Context context) {
        // Let any NullPointerException from the mocked static method propagate.
        ConfigurationWatchList watchList = getConfigurationWatchList(context);
        if (watchList == null) {
            return null;
        }
        // Propagate any RuntimeException thrown by getMainURL().
        return watchList.getMainURL();
    }

    /**
     * Add the supplied URL to the watch list of the given context.
     *
     * @param context the Logback context
     * @param url     the URL to watch
     */
//     public static void addToWatchList(Context context, URL url) {
//         ConfigurationWatchList watchList = getConfigurationWatchList(context);
//         if (watchList != null) {
//             watchList.add(url);
//         }
//     }

    /**
     * Set the main watch URL for the given context.
     *
     * @param context the Logback context
     * @param url     the URL to set as the main watch URL
     */
    public static void setMainWatchURL(Context context, URL url) {
        ConfigurationWatchList watchList = getConfigurationWatchList(context);
        if (watchList != null) {
            watchList.setMainURL(url);
        }
    }

    @Test
    void getMainWatchURL_returnsMainURL_whenWatchListExists() throws Exception {
        // GIVEN
        URL expectedUrl = new URL("http://example.com/config.xml");
        // Stub the static method getConfigurationWatchList to return our mocked watch list
        utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(watchList);
        // Stub the watch list's getMainURL method
        when(watchList.getMainURL()).thenReturn(expectedUrl);
        // WHEN
        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(context);
        // THEN
        assertEquals(expectedUrl, actualUrl);
    }

    @Test
    void getMainWatchURL_returnsNull_whenWatchListIsNull() {
        // GIVEN
        utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(null);
        // WHEN
        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(context);
        // THEN
        assertNull(actualUrl);
    }

    @Test
    void getMainWatchURL_throwsNullPointerException_whenContextIsNull() {
        // GIVEN: make the static helper throw NPE when called with a null context
        utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(null)).thenThrow(new NullPointerException("Context is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.getMainWatchURL(null));
    }

    @Test
    void getMainWatchURL_returnsNull_whenWatchListMainURLIsNull() {
        // GIVEN
        utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(watchList);
        when(watchList.getMainURL()).thenReturn(null);
        // WHEN
        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(context);
        // THEN
        assertNull(actualUrl);
    }

    @Test
    void getMainWatchURL_returnsFileSchemeURL_unchanged() throws Exception {
        // GIVEN
        URL fileUrl = new URL("file:/tmp/config.xml");
        utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(watchList);
        when(watchList.getMainURL()).thenReturn(fileUrl);
        // WHEN
        URL actualUrl = ConfigurationWatchListUtil.getMainWatchURL(context);
        // THEN
        assertEquals(fileUrl, actualUrl);
        assertEquals("file", actualUrl.getProtocol());
    }

    @Test
    void getMainWatchURL_propagatesRuntimeException_fromWatchListGetMainURL() {
        // GIVEN
        RuntimeException boom = new RuntimeException("boom");
        utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(watchList);
        when(watchList.getMainURL()).thenThrow(boom);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.getMainWatchURL(context));
        assertSame(boom, thrown);
    }

    @Test
    void getMainWatchURL_propagatesRuntimeException_fromGetConfigurationWatchList() {
        // GIVEN
        RuntimeException boom = new RuntimeException("boom");
        utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenThrow(boom);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.getMainWatchURL(context));
        assertSame(boom, thrown);
    }
}