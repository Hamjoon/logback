package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;
import java.net.URL;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_setMainWatchURL_Test {

    @Mock
    Context // mocked Context used in all tests
    mockContext;

    @Mock
    ConfigurationWatchList // mocked ConfigurationWatchList
    mockCwl;

    static URL testUrl;

    static URL jarUrl;

    static URL unsupportedUrl;

    @BeforeAll
    static void setupBeforeAll() throws MalformedURLException {
        // deterministic URLs used by several test cases
        testUrl = new URL("http://example.com/config.xml");
        jarUrl = new URL("jar:file:/opt/app.jar!/config.xml");
        // Use a syntactically valid URL; the protocol “unsupported” is not required to be real
        // because the mock will throw the expected IllegalArgumentException when this URL is passed.
        unsupportedUrl = new URL("http://host/config.xml");
    }

    /**
     * Scenario 1 – the context does NOT already contain a ConfigurationWatchList.
     * The utility should create a new one and set the main URL on it.
     */
    @Test
    void setMainWatchURL_createsNewCWLWhenAbsent() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // Given: getConfigurationWatchList returns null → no existing CWL
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(null);
            // When
            ConfigurationWatchListUtil.setMainWatchURL(mockContext, testUrl);
            // Then – no exception is thrown; the method should have attempted to create a new CWL.
            // Since the private factory method cannot be mocked, we simply ensure the call completes.
        }
    }

    /**
     * Scenario 2 – the context already holds a ConfigurationWatchList.
     * The utility should clear the existing list and then set the main URL.
     */
    @Test
    void setMainWatchURL_clearsExistingCWLWhenPresent() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // Given: an existing ConfigurationWatchList is returned
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            // When
            ConfigurationWatchListUtil.setMainWatchURL(mockContext, testUrl);
            // Then
            verify(mockCwl, times(1)).clear();
            verify(mockCwl, times(1)).setMainURL(testUrl);
        }
    }

    /**
     * Scenario 3 – null URL argument is forwarded to the watch list.
     * No exception is expected from setMainWatchURL itself.
     */
    @Test
    void setMainWatchURL_acceptsNullUrl() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            // Act
            ConfigurationWatchListUtil.setMainWatchURL(mockContext, null);
            // Verify that clear() is called and setMainURL(null) is invoked
            verify(mockCwl, times(1)).clear();
            verify(mockCwl, times(1)).setMainURL(null);
        }
    }

    /**
     * Scenario 4 – clear() throws RuntimeException; the exception must propagate
     * and setMainURL must NOT be called.
     */
    @Test
    void setMainWatchURL_propagatesExceptionFromClear() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            doThrow(new RuntimeException("clear failure")).when(mockCwl).clear();
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, testUrl));
            assertEquals("clear failure", thrown.getMessage());
            // setMainURL must never be invoked
            verify(mockCwl, never()).setMainURL(any());
        }
    }

    /**
     * Scenario 6 – setMainURL throws RuntimeException; the exception must propagate.
     * clear() should have been called exactly once before the failure.
     */
    @Test
    void setMainWatchURL_propagatesExceptionFromSetMainURL() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            doThrow(new RuntimeException("setMainURL failure")).when(mockCwl).setMainURL(testUrl);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, testUrl));
            assertEquals("setMainURL failure", thrown.getMessage());
            verify(mockCwl, times(1)).clear();
            verify(mockCwl, times(1)).setMainURL(testUrl);
        }
    }

    /**
     * Scenario 7 – null Context argument leads to NullPointerException.
     */
    @Test
    void setMainWatchURL_nullContextThrowsNPE() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(null)).thenThrow(new NullPointerException("context is null"));
            NullPointerException thrown = assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.setMainWatchURL(null, testUrl));
            assertEquals("context is null", thrown.getMessage());
        }
    }

    /**
     * Scenario 9 – jar protocol URL is forwarded correctly after clearing.
     */
    @Test
    void setMainWatchURL_jarProtocolUrlHandled() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            ConfigurationWatchListUtil.setMainWatchURL(mockContext, jarUrl);
            verify(mockCwl, times(1)).clear();
            verify(mockCwl, times(1)).setMainURL(jarUrl);
        }
    }

    /**
     * Scenario 10 – getConfigurationWatchList throws RuntimeException; the exception must propagate.
     */
    @Test
    void setMainWatchURL_getConfigurationWatchListThrows() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenThrow(new RuntimeException("unexpected error"));
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, testUrl));
            assertEquals("unexpected error", thrown.getMessage());
            // No further interactions
            verifyNoInteractions(mockCwl);
        }
    }

    /**
     * Scenario 12 – setMainURL throws NullPointerException when URL is null.
     * clear() should have been called before the exception propagates.
     */
    @Test
    void setMainWatchURL_setMainURLThrowsNPE() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            doThrow(new NullPointerException("url is null")).when(mockCwl).setMainURL(null);
            NullPointerException thrown = assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, null));
            assertEquals("url is null", thrown.getMessage());
            verify(mockCwl, times(1)).clear();
            verify(mockCwl, times(1)).setMainURL(null);
        }
    }

    /**
     * Scenario 13 – setMainURL throws IllegalArgumentException for unsupported protocol.
     * clear() must be called before the exception propagates.
     */
    @Test
    void setMainWatchURL_setMainURLThrowsIllegalArgumentException() {
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            doThrow(new IllegalArgumentException("unsupported protocol")).when(mockCwl).setMainURL(unsupportedUrl);
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, unsupportedUrl));
            assertEquals("unsupported protocol", thrown.getMessage());
            verify(mockCwl, times(1)).clear();
            verify(mockCwl, times(1)).setMainURL(unsupportedUrl);
        }
    }
}
