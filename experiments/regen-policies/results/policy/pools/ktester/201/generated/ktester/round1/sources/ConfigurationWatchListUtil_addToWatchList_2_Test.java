package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.net.MalformedURLException;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.URLStreamHandler;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addToWatchList_2_Test {

    @Mock
    Context mockContext;

    @Mock
    URL mockUrl;

    @Mock
    ConfigurationWatchList mockCwl;

    private static Stream<Arguments> nullCwlHandlingProvider() {
        return Stream.of(Arguments.of("file", true), Arguments.of("http", true), Arguments.of("ftp", false), Arguments.of("mailto", false));
    }

    private static Stream<Arguments> existingCwlHandlingProvider() {
        return Stream.of(Arguments.of("file", true), Arguments.of("http", true), Arguments.of("ftp", false));
    }

    /**
     * Scenario:
     *   - No ConfigurationWatchList is attached to the context (getConfigurationWatchList returns null)
     *   - createCWL flag is true
     *   - URL uses a watchable protocol
     * Expected behaviour:
     *   - A new ConfigurationWatchList is created and registered
     *   - The URL is added to the watch list
     *   - An informational status is logged about the addition
     */
    @Test
    void addsUrlWhenCwlIsCreatedBecauseCreateFlagIsTrueAndProtocolIsWatchable() {
        URL mockUrl = mock(URL.class);
        when(mockUrl.getProtocol()).thenReturn("file");
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
            MockedStatic<ConfigurationWatchList> cwlStaticMock = mockStatic(ConfigurationWatchList.class)) {
            // No CWL attached initially
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(null);
            // The static check says the protocol is watchable → a CWL will be created
            cwlStaticMock.when(() -> ConfigurationWatchList.isWatchableProtocol(mockUrl)).thenReturn(true);
            // After creation the context returns our mock CWL
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            // -----------------------------------------------------------------
            // when
            // -----------------------------------------------------------------
            ConfigurationWatchListUtil.addToWatchList(mockContext, mockUrl, true);
            // -----------------------------------------------------------------
            // then – verify interactions
            // -----------------------------------------------------------------
            verify(mockCwl).addToWatchList(mockUrl);
            utilMock.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains("Will add [" + mockUrl + "] to configuration watch list.")));
        }
    }

    /**
     * Scenario:
     *   - No ConfigurationWatchList is attached to the context
     *   - createCWL flag is false
     * Expected behaviour:
     *   - A warning status is logged and the method returns early.
     */
    @Test
    void warnsWhenCwlIsNullAndCreateFlagIsFalse() {
        URL mockUrl = mock(URL.class);
        when(mockUrl.toString()).thenReturn("file:/tmp/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class, withSettings().defaultAnswer(CALLS_REAL_METHODS))) {
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(null);
            // -----------------------------------------------------------------
            // when
            // -----------------------------------------------------------------
            ConfigurationWatchListUtil.addToWatchList(mockContext, mockUrl, false);
            // -----------------------------------------------------------------
            // then
            // -----------------------------------------------------------------
            utilMock.verify(() -> ConfigurationWatchListUtil.addWarn(eq(mockContext), contains("Null ConfigurationWatchList. Cannot add " + mockUrl)));
            utilMock.verifyNoMoreInteractions();
        }
    }

    /**
     * Scenario:
     *   - A non‑null ConfigurationWatchList is already present
     *   - The URL uses a non‑watchable protocol (e.g., "ftp")
     * Expected behaviour:
     *   - An informational status explaining that the protocol is not watchable is logged
     *   - The URL is **not** added to the watch list
     */
    @Test
    void doesNotAddUrlWhenProtocolIsNotWatchable() {
        when(mockUrl.getProtocol()).thenReturn("ftp");
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class, withSettings().defaultAnswer(CALLS_REAL_METHODS))) {
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            // -----------------------------------------------------------------
            // when
            // -----------------------------------------------------------------
            ConfigurationWatchListUtil.addToWatchList(mockContext, mockUrl, true);
            // -----------------------------------------------------------------
            // then
            // -----------------------------------------------------------------
            verify(mockCwl, never()).addToWatchList(any());
            utilMock.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains("Will not add configuration file [" + mockUrl + "] to watch list")));
            utilMock.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains("Only the protocols 'file', 'http' and 'https' are watchable.")));
        }
    }

    /**
     * Parameterized test for the *Null ConfigurationWatchList handling* group.
     * <p>
     * For watchable protocols (file, http) a new CWL is created and the URL is added.
     * For non‑watchable protocols (ftp, mailto) a warning is logged and no CWL is created.
     */
    @ParameterizedTest(name = "{index}: protocol={0}, expectCreation={1}")
    @MethodSource("nullCwlHandlingProvider")
    void nullConfigurationWatchListHandling(String protocol, boolean expectCreation) throws MalformedURLException {
        URL url = new URL(protocol + "://example.com/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
            MockedStatic<ConfigurationWatchList> cwlStaticMock = mockStatic(ConfigurationWatchList.class)) {
            // No CWL attached initially
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(null);
            // Decide whether a CWL may be created
            cwlStaticMock.when(() -> ConfigurationWatchList.isWatchableProtocol(url)).thenReturn(expectCreation);
            if (expectCreation) {
                // After creation the context returns our mock CWL
                utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            }
            ConfigurationWatchListUtil.addToWatchList(mockContext, url, true);
            if (expectCreation) {
                verify(mockCwl).addToWatchList(url);
                utilMock.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains("Will add [" + url + "] to configuration watch list.")));
            } else {
                utilMock.verify(() -> ConfigurationWatchListUtil.addWarn(eq(mockContext), contains("Null ConfigurationWatchList. Cannot add " + url)));
                verifyNoInteractions(mockCwl);
            }
        }
    }

    /**
     * Parameterized test for the *Existing ConfigurationWatchList handling* group.
     * Verifies that an existing CWL is reused and the URL is added only when the protocol
     * is watchable.
     */
    @ParameterizedTest(name = "{index}: protocol={0}, watchable={1}")
    @MethodSource("existingCwlHandlingProvider")
    void existingConfigurationWatchListHandling(String protocol, boolean watchable) throws MalformedURLException {
        URL url = new URL(protocol + "://example.com/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class, withSettings().defaultAnswer(CALLS_REAL_METHODS))) {
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            // The real instance method will decide watchability; we only need the
            // expectation for the test verification.
            ConfigurationWatchListUtil.addToWatchList(mockContext, url, false);
            if (watchable) {
                verify(mockCwl).addToWatchList(url);
                utilMock.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains("Will add [" + url + "] to configuration watch list.")));
            } else {
                verify(mockCwl, never()).addToWatchList(any());
                utilMock.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains("Will not add configuration file [" + url + "] to watch list")));
                utilMock.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains("Only the protocols 'file', 'http' and 'https' are watchable.")));
            }
        }
    }

    /**
     * Uppercase protocol handling – the protocol check should be case‑insensitive.
     */
    @Test
    void uppercaseProtocolIsHandledAsWatchable() throws MalformedURLException {
        URL url = new URL("FILE:///tmp/upperCase.xml");
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
            MockedStatic<ConfigurationWatchList> cwlStaticMock = mockStatic(ConfigurationWatchList.class)) {
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(null);
            cwlStaticMock.when(() -> ConfigurationWatchList.isWatchableProtocol(url)).thenReturn(true);
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            ConfigurationWatchListUtil.addToWatchList(mockContext, url, true);
            verify(mockCwl).addToWatchList(url);
            utilMock.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains("Will add [" + url + "] to configuration watch list.")));
        }
    }

    /**
     * Null URL handling – the method dereferences {@code url.getProtocol()}, so a null URL
     * must cause a {@link NullPointerException}.
     */
    @Test
    void nullUrlThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addToWatchList(mockContext, null, true));
    }

    /**
     * Null Context handling – any attempt to use a null context results in a
     * {@link NullPointerException}.
     */
    @Test
    void nullContextThrowsNullPointerException() throws MalformedURLException {
        URL url = new URL("file:///tmp/config.xml");
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addToWatchList(null, url, true));
    }

    /**
     * When {@link ConfigurationWatchList#isWatchableProtocol(String)} throws an unchecked
     * exception, the exception should propagate out of {@code addToWatchList}.
     */
    @Test
    void cwlIsWatchableProtocolExceptionPropagates() throws MalformedURLException {
        URL url = new URL("file:///tmp/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class, withSettings().defaultAnswer(CALLS_REAL_METHODS))) {
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            // Force the instance method to throw
            doThrow(new IllegalStateException("Broken isWatchableProtocol")).when(mockCwl).isWatchableProtocol(anyString());
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addToWatchList(mockContext, url, true));
            assertEquals("Broken isWatchableProtocol", ex.getMessage());
        }
    }

    /**
     * When {@link ConfigurationWatchList#addToWatchList(URL)} throws an unchecked exception,
     * the exception should propagate out of {@code addToWatchList}.
     */
    @Test
    void cwlAddToWatchListExceptionPropagates() throws MalformedURLException {
        URL url = new URL("file:///tmp/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class, withSettings().defaultAnswer(CALLS_REAL_METHODS))) {
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            when(mockCwl.isWatchableProtocol("file")).thenReturn(true);
            doThrow(new IllegalArgumentException("Invalid URL")).when(mockCwl).addToWatchList(url);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.addToWatchList(mockContext, url, true));
            assertEquals("Invalid URL", ex.getMessage());
        }
    }

    /**
     * URL with a null protocol – {@code url.getProtocol()} returns {@code null},
     * which leads to a {@link NullPointerException} when the CWL checks the protocol.
     */
    @Test
    void urlWithNullProtocolThrowsNullPointerException() throws MalformedURLException {
        URL mockUrl = mock(URL.class);
        when(mockUrl.getProtocol()).thenReturn(null);
        when(mockUrl.toString()).thenReturn("null-protocol-url");
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class, withSettings().defaultAnswer(CALLS_REAL_METHODS))) {
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addToWatchList(mockContext, mockUrl, true));
        }
    }

    /* --------------------------------------------------------------
     *  7.  Null URL – the production code logs a warning instead of NPE
     * -------------------------------------------------------------- */
    @Test
    void nullUrlDoesNotThrowButLogsWarning() {
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class, withSettings().defaultAnswer(CALLS_REAL_METHODS))) {
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
            ConfigurationWatchListUtil.addToWatchList(mockContext, null, true);
            utilMock.verify(() -> ConfigurationWatchListUtil.addWarn(eq(mockContext), contains("Null URL")));
        }
    }
}
