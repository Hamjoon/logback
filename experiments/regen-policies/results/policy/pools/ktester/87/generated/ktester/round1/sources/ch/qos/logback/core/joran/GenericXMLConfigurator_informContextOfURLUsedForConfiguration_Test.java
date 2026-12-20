package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_Test {

    @Mock
    Context // mock of the Context dependency
    mockContext;

    private static Stream<Arguments> validInputProvider() throws Exception {
        return Stream.of(Arguments.of("Normal file URL", mock(Context.class), new URL("file:/tmp/config.xml")), Arguments.of("HTTP URL with query string and non‑ASCII characters", mock(Context.class), new URL("http://example.com/config?param=value&other=äöü")));
    }

    private static Stream<Arguments> nullArgumentProvider() throws Exception {
        return Stream.of(Arguments.of("Null context, non‑null URL", null, new URL("file:/tmp/config.xml")), Arguments.of("Non‑null context, null URL", mock(Context.class), null), Arguments.of("Both context and URL null", null, null));
    }

    @Test
    void shouldCallConfigurationWatchListUtil_withGivenContextAndUrl() throws Exception {
        // GIVEN
        URL url = new URL("http://example.com/config.xml");
        // Mock the static method in ConfigurationWatchListUtil
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // WHEN
            GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, url);
            // THEN
            mockedStatic.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, url));
        }
    }

    @Test
    void shouldCallConfigurationWatchListUtil_whenContextIsNull() throws Exception {
        // GIVEN
        Context nullContext = null;
        URL url = new URL("http://example.com/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // WHEN
            GenericXMLConfigurator.informContextOfURLUsedForConfiguration(nullContext, url);
            // THEN
            mockedStatic.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(nullContext, url));
        }
    }

    @Test
    void shouldCallConfigurationWatchListUtil_whenUrlIsNull() throws Exception {
        // GIVEN
        URL nullUrl = null;
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // WHEN
            GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, nullUrl);
            // THEN
            mockedStatic.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, nullUrl));
        }
    }

    /* ---------------------------------------------------------
     *  Valid inputs – normal operation (including special chars)
     * --------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validInputProvider")
    void shouldCallConfigurationWatchListUtil_withValidInputs(String description, Context context, URL url) {
        // GIVEN – a mocked static ConfigurationWatchListUtil
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // WHEN
            GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, url);
            // THEN – verify that the static method was called exactly once with the given args
            mockedStatic.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(context, url));
        }
    }

    /* ---------------------------------------------------------
     *  Null arguments – expect NullPointerException propagation
     * --------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullArgumentProvider")
    void shouldPropagateNullPointerExceptionWhenArgumentsAreNull(String description, Context context, URL url) {
        // GIVEN – mock static method to throw NPE when called with null arguments
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.setMainWatchURL(context, url)).thenThrow(NullPointerException.class);
            // WHEN / THEN – the wrapper should let the NPE bubble up
            assertThrows(NullPointerException.class, () -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, url));
        }
    }

    /* ---------------------------------------------------------
     *  Exception propagation from ConfigurationWatchListUtil
     * --------------------------------------------------------- */
    @Test
    void shouldPropagateRuntimeExceptionFromConfigurationWatchListUtil() throws Exception {
        // GIVEN – a context that will cause the static method to throw a RuntimeException
        RuntimeException simulated = new RuntimeException("simulated failure");
        URL url = new URL("file:/tmp/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, url)).thenThrow(simulated);
            // WHEN / THEN – the wrapper must not swallow the exception
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, url));
            assertSame(simulated, thrown, "The original exception should be propagated unchanged");
        }
    }

    /* ---------------------------------------------------------
     *  Unsupported URL scheme – expect IllegalArgumentException
     * --------------------------------------------------------- */
    @Test
    void shouldPropagateIllegalArgumentExceptionForUnsupportedUrlScheme() throws Exception {
        // GIVEN – an FTP URL; we simulate that ConfigurationWatchListUtil rejects it
        URL ftpUrl = new URL("ftp://example.com/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, ftpUrl)).thenThrow(IllegalArgumentException.class);
            // WHEN / THEN – IllegalArgumentException should be propagated
            assertThrows(IllegalArgumentException.class, () -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, ftpUrl));
        }
    }
}
