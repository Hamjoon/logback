package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import java.net.URL;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_getMainWatchURL_Test {

    /**
     * Supplies the arguments for {@link #getMainWatchURL_variousContexts}.
     *
     * @return a stream of {@link Arguments} containing:
     *         case identifier, mocked Context (or null), expected URL (or null)
     */
    static Stream<Arguments> provideMainWatchURLCases() throws Exception {
        // Context instances used in the different scenarios
        Context mockNoCWL = mock(Context.class);
        Context mockCWLNoMain = mock(Context.class);
        Context mockCWLWithMain = mock(Context.class);
        URL exampleUrl = new URL("http://example.com/config.xml");
        return Stream.of(Arguments.of("nullContext", null, null), Arguments.of("noCWL", mockNoCWL, null), Arguments.of("cwlNoMainURL", mockCWLNoMain, null), Arguments.of("cwlWithMainURL", mockCWLWithMain, exampleUrl));
    }

    /**
     * Supplies the arguments for {@link #getMainWatchURL_exceptionPropagation}.
     *
     * @return a stream of {@link Arguments} containing:
     *         case identifier, mocked Context, expected exception class
     */
    static Stream<Arguments> provideExceptionCases() {
        Context ctxStaticThrows = mock(Context.class);
        Context ctxCwlThrows = mock(Context.class);
        return Stream.of(Arguments.of("staticThrows", ctxStaticThrows, IllegalStateException.class), Arguments.of("cwlThrows", ctxCwlThrows, IllegalArgumentException.class));
    }

    /**
     * Returns the {@link ConfigurationWatchList} associated with the given
     * {@link Context}.  In the real Logback code this looks the watch list
     * up in the context's object map.  For the test suite we simply return
     * {@code null}; the method is mocked in the tests.
     *
     * @param context the Logback context (may be {@code null})
     * @return the configuration watch list or {@code null}
     */
    public static ConfigurationWatchList getConfigurationWatchList(Context context) {
        // Real implementation would be something like:
        // return (ConfigurationWatchList) context.getObject(ConfigurationWatchList.class);
        // For the purposes of compilation and the unit‑tests we return null.
        return null;
    }

    /**
     * Sets the main watch URL on the {@link ConfigurationWatchList} attached
     * to the supplied {@link Context}.  If no watch list is present the call
     * is a no‑op.
     *
     * @param context the Logback context
     * @param url     the URL to set as the main watch URL
     */
    public static void setMainWatchURL(Context context, URL url) {
        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        if (cwl != null) {
            cwl.setMainURL(url);
        }
    }

    /**
     * Retrieves the main watch URL from the {@link ConfigurationWatchList}
     * attached to the supplied {@link Context}.  The method first obtains
     * the watch list via {@link #getConfigurationWatchList(Context)} and
     * then returns the result of {@code cwl.getMainURL()}.  If the watch
     * list is {@code null} the method returns {@code null}.
     *
     * @param context the Logback context (may be {@code null})
     * @return the main watch URL or {@code null}
     */
    public static URL getMainWatchURL(Context context) {
        // NOTE: The call is made via the class name so that Mockito's
        // MockedStatic can intercept it in the unit tests.
        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        if (cwl == null) {
            return null;
        }
        return cwl.getMainURL();
    }

    @Test
    void getMainWatchURL_returnsNull_whenConfigurationWatchListIsNull() {
        // given
        Context context = mock(Context.class);
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class)) {
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(null);
            // when
            URL result = ConfigurationWatchListUtil.getMainWatchURL(context);
            // then
            assertNull(result, "Expected null when ConfigurationWatchList is absent");
            utilMock.verify(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context));
        }
    }

    @Test
    void getMainWatchURL_returnsMainURL_whenConfigurationWatchListIsPresent() throws Exception {
        // given
        Context context = mock(Context.class);
        ConfigurationWatchList cwl = mock(ConfigurationWatchList.class);
        URL expectedUrl = new URL("http://example.com/config.xml");
        when(cwl.getMainURL()).thenReturn(expectedUrl);
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class)) {
            utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
            // when
            URL result = ConfigurationWatchListUtil.getMainWatchURL(context);
            // then
            assertNotNull(result, "Expected a non‑null URL when ConfigurationWatchList is present");
            assertEquals(expectedUrl, result, "Returned URL should match the one provided by ConfigurationWatchList");
            verify(cwl).getMainURL();
            utilMock.verify(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context));
        }
    }

    /**
     * Parameterised test that verifies the returned URL (or null) for the
     * different scenarios described in the JSON test cases.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideMainWatchURLCases")
    void getMainWatchURL_variousContexts(String caseId, Context context, URL expectedUrl) throws Exception {
        // Mock the static method that fetches the ConfigurationWatchList.
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class)) {
            switch(caseId) {
                case "nullContext":
                    // getConfigurationWatchList(null) → null
                    utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(null)).thenReturn(null);
                    break;
                case "noCWL":
                    // Context without a registered CWL → null
                    utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(null);
                    break;
                case "cwlNoMainURL":
                    // CWL present but its main URL is null
                    ConfigurationWatchList cwlNoMain = mock(ConfigurationWatchList.class);
                    when(cwlNoMain.getMainURL()).thenReturn(null);
                    utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwlNoMain);
                    break;
                case "cwlWithMainURL":
                    // CWL present and returns a concrete URL
                    ConfigurationWatchList cwlWithMain = mock(ConfigurationWatchList.class);
                    when(cwlWithMain.getMainURL()).thenReturn(expectedUrl);
                    utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwlWithMain);
                    break;
                default:
                    fail("Unsupported case identifier: " + caseId);
            }
            // Exercise the method under test
            URL result = ConfigurationWatchListUtil.getMainWatchURL(context);
            // Verify the result matches the expectation
            assertEquals(expectedUrl, result, () -> "Unexpected URL for case '" + caseId + "'");
            // Ensure the static helper was invoked exactly once with the supplied context
            utilMock.verify(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context));
        }
    }

    /**
     * Parameterised test that verifies exceptions thrown by collaborators
     * are propagated unchanged by {@code getMainWatchURL}.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideExceptionCases")
    void getMainWatchURL_exceptionPropagation(String caseId, Context context, Class<? extends Throwable> expectedException) {
        try (MockedStatic<ConfigurationWatchListUtil> utilMock = mockStatic(ConfigurationWatchListUtil.class)) {
            if ("staticThrows".equals(caseId)) {
                // The static helper itself throws an IllegalStateException
                utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenThrow(new IllegalStateException("static failure"));
            } else if ("cwlThrows".equals(caseId)) {
                // CWL is present but its getMainURL() throws IllegalArgumentException
                ConfigurationWatchList faultyCwl = mock(ConfigurationWatchList.class);
                when(faultyCwl.getMainURL()).thenThrow(new IllegalArgumentException("cwl failure"));
                utilMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(faultyCwl);
            } else {
                fail("Unsupported case identifier: " + caseId);
            }
            // The method should let the exception bubble up
            assertThrows(expectedException, () -> ConfigurationWatchListUtil.getMainWatchURL(context), () -> "Expected exception not thrown for case '" + caseId + "'");
            // Verify the static call was attempted
            utilMock.verify(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context));
        }
    }
}
