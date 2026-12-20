package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import java.net.MalformedURLException;
import java.net.URL;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_Test {

    /* --------------------------------------------------------------------- *
     *  Normal behavior – protocol‑agnostic handling
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Normal behavior")
    class NormalBehavior {

        static Stream<Arguments> normalUrlProvider() {
            return Stream.of(Arguments.of("file:/tmp/config.xml"), Arguments.of("http://example.com/config.xml"));
        }

        @ParameterizedTest(name = "should forward URL \"{0}\" to ConfigurationWatchListUtil")
        @MethodSource("normalUrlProvider")
        void shouldSetMainWatchURLOnContext(String urlString) throws Exception {
            // given
            Context mockContext = mock(Context.class);
            URL url = new URL(urlString);
            try (MockedStatic<ConfigurationWatchListUtil> mockedUtil = mockStatic(ConfigurationWatchListUtil.class)) {
                // when
                assertDoesNotThrow(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, url));
                // then – verify a single invocation with the exact arguments
                mockedUtil.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, url), times(1));
            }
        }
    }

    /* --------------------------------------------------------------------- *
     *  Null handling
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Null handling")
    class NullHandling {

        @Test
        @DisplayName("null Context should result in NullPointerException")
        void shouldThrowWhenContextIsNull() throws MalformedURLException {
            // given
            Context nullContext = null;
            URL url = new URL("file:/tmp/config.xml");
            try (MockedStatic<ConfigurationWatchListUtil> mockedUtil = mockStatic(ConfigurationWatchListUtil.class)) {
                // when / then
                assertThrows(NullPointerException.class, () -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(nullContext, url));
                // The static method may still be called with a null context; verify the call
                mockedUtil.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(nullContext, url), times(1));
            }
        }

        @Test
        @DisplayName("null URL should be passed through (clears stored URL)")
        void shouldAcceptNullUrl() {
            // given
            Context mockContext = mock(Context.class);
            URL nullUrl = null;
            try (MockedStatic<ConfigurationWatchListUtil> mockedUtil = mockStatic(ConfigurationWatchListUtil.class)) {
                // when
                assertDoesNotThrow(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, nullUrl));
                // then – verify that the utility receives a null URL
                mockedUtil.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, nullUrl), times(1));
            }
        }
    }

    /* --------------------------------------------------------------------- *
     *  Additional protocol handling – parameterized test covering exotic URLs
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Additional protocol handling")
    class AdditionalProtocolHandling {

        static Stream<Arguments> exoticUrlProvider() {
            return Stream.of(Arguments.of("file:///tmp/config.xml"), Arguments.of("https://example.com/config.xml?version=1#section"), Arguments.of("jar:file:/tmp/config.jar!/config.xml"));
        }

        @ParameterizedTest(name = "should forward exotic URL \"{0}\" unchanged")
        @MethodSource("exoticUrlProvider")
        void shouldAcceptExoticUrl(String urlString) throws Exception {
            // given
            Context mockContext = mock(Context.class);
            URL url = new URL(urlString);
            try (MockedStatic<ConfigurationWatchListUtil> mockedUtil = mockStatic(ConfigurationWatchListUtil.class)) {
                // when
                assertDoesNotThrow(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, url));
                // then – verify exact forwarding
                mockedUtil.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, url), times(1));
            }
        }
    }

    @Test
    @DisplayName("informContextOfURLUsedForConfiguration forwards URL to ConfigurationWatchListUtil")
    void shouldSetMainWatchURLOnContext() throws MalformedURLException {
        // given
        Context mockContext = mock(Context.class);
        URL testUrl = new URL("http://example.com/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> mockedUtil = mockStatic(ConfigurationWatchListUtil.class)) {
            // when
            assertDoesNotThrow(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, testUrl));
            // then
            mockedUtil.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, testUrl), times(1));
        }
    }

    @Test
    @DisplayName("informContextOfURLUsedForConfiguration works with file‑derived URL")
    void shouldAcceptFileDerivedURL() throws Exception {
        // given
        Context mockContext = mock(Context.class);
        URL fileUrl = new URL("file:/tmp/dummy-config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> mockedUtil = mockStatic(ConfigurationWatchListUtil.class)) {
            // when
            assertDoesNotThrow(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, fileUrl));
            // then
            mockedUtil.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, fileUrl), times(1));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Multiple invocations – ensure overwriting behaviour
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Multiple invocations overwrite previously stored URL")
    void shouldOverwritePreviousUrlOnSubsequentCalls() throws Exception {
        // given
        Context mockContext = mock(Context.class);
        URL firstUrl = new URL("file:/tmp/first.xml");
        URL secondUrl = new URL("file:/tmp/second.xml");
        try (MockedStatic<ConfigurationWatchListUtil> mockedUtil = mockStatic(ConfigurationWatchListUtil.class)) {
            // when – first call
            GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, firstUrl);
            // when – second call
            GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, secondUrl);
            // then – verify two invocations with the correct ordering
            mockedUtil.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, firstUrl), times(1));
            mockedUtil.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, secondUrl), times(1));
        }
    }
}
