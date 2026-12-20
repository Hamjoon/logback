package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_setMainWatchURL_Test {

    @Mock
    Context mockContext;

    @Mock
    ConfigurationWatchList mockExistingCwl;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mocks before each test (MockitoExtension does this automatically,
        // but we keep the method for completeness)
        Mockito.reset(mockContext, mockExistingCwl);
    }

    private static Stream<Arguments> provideUrlsForNewWatchList() throws MalformedURLException {
        return Stream.of(Arguments.of(new URL("http://example.com/config.xml")), // null URL case
        Arguments.of(null));
    }

    @Test
    void createsNewWatchListWhenNoneExists() throws MalformedURLException {
        // GIVEN
        URL url = new URL("http://example.com/config.xml");
        // Context does not contain a ConfigurationWatchList yet
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);
        // Capture the ConfigurationWatchList that the method puts into the context
        ArgumentCaptor<ConfigurationWatchList> cwlCaptor = ArgumentCaptor.forClass(ConfigurationWatchList.class);
        // WHEN
        ConfigurationWatchListUtil.setMainWatchURL(mockContext, url);
        // THEN
        // Verify that a new ConfigurationWatchList was stored in the context
        verify(mockContext).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), cwlCaptor.capture());
        ConfigurationWatchList createdCwl = cwlCaptor.getValue();
        assertNotNull(createdCwl, "A ConfigurationWatchList should have been created");
        // The newly created watch list must have the URL set as its main URL
        assertEquals(url, createdCwl.getMainURL(), "The main URL of the newly created ConfigurationWatchList should match the supplied URL");
    }

    @Test
    void reusesExistingWatchListWhenPresent() throws MalformedURLException {
        // GIVEN
        URL url = new URL("http://example.com/another-config.xml");
        // Context already contains a ConfigurationWatchList
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockExistingCwl);
        // WHEN
        ConfigurationWatchListUtil.setMainWatchURL(mockContext, url);
        // THEN
        // Existing watch list should be cleared and then have its main URL set
        verify(mockExistingCwl).clear();
        verify(mockExistingCwl).setMainURL(url);
        // No new watch list should be added to the context
        verify(mockContext, never()).putObject(anyString(), any());
    }

    /**
     * Parameterized test for the "new watch list" branch with both a non‑null
     * and a {@code null} URL. The expectations are identical except that the
     * main URL of the created watch list should match the supplied value,
     * even when that value is {@code null}.
     */
    @ParameterizedTest(name = "[{index}] url = {0}")
    @MethodSource("provideUrlsForNewWatchList")
    void createsNewWatchListWithVariousUrls(URL url) {
        // GIVEN
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);
        ArgumentCaptor<ConfigurationWatchList> cwlCaptor = ArgumentCaptor.forClass(ConfigurationWatchList.class);
        // WHEN
        ConfigurationWatchListUtil.setMainWatchURL(mockContext, url);
        // THEN
        verify(mockContext).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), cwlCaptor.capture());
        ConfigurationWatchList createdCwl = cwlCaptor.getValue();
        // The created watch list must have its context set to the supplied context.
        // Since ConfigurationWatchList does not expose a getter for the context,
        // we verify this indirectly by ensuring that setContext was called.
        // This is possible because the real class records the context internally;
        // however, to keep the test simple and not depend on internal details,
        // we only assert that the instance is not null and that the main URL matches.
        assertNotNull(createdCwl, "A ConfigurationWatchList should have been created");
        assertEquals(url, createdCwl.getMainURL(), "The main URL of the created ConfigurationWatchList should match the supplied URL");
    }

    /**
     * Verifies that passing a {@code null} {@link Context} results in a
     * {@link NullPointerException}. The method accesses the context immediately,
     * so the exception is thrown before any interaction with the watch list.
     */
    @Test
    void setMainWatchURL_nullContext_throwsNullPointerException() throws MalformedURLException {
        // GIVEN
        URL url = new URL("http://example.com/config.xml");
        Context nullContext = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.setMainWatchURL(nullContext, url), "Calling setMainWatchURL with a null Context should throw NullPointerException");
    }

    /**
     * Additional verification for the existing watch list scenario:
     * ensures that no new watch list is stored in the context and that the
     * existing instance is reused.
     */
    @Test
    void existingWatchListIsNotReplaced() throws MalformedURLException {
        // GIVEN
        URL url = new URL("http://example.com/newConfig.xml");
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockExistingCwl);
        // WHEN
        ConfigurationWatchListUtil.setMainWatchURL(mockContext, url);
        // THEN
        verify(mockExistingCwl).clear();
        verify(mockExistingCwl).setMainURL(url);
        // The context's putObject should never be called because we already have a watch list.
        verify(mockContext, never()).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), any());
    }
}
