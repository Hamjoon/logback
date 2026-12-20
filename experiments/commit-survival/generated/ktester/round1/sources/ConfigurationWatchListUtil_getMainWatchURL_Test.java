package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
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

    private MockedStatic<ConfigurationWatchListUtil> utilMock;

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
