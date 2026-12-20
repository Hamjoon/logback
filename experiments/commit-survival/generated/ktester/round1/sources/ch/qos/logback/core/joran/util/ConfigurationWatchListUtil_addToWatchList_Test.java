package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addToWatchList_Test {

    /**
     * Mocked static scope for {@link ConfigurationWatchListUtil}.
     */
    private MockedStatic<ConfigurationWatchListUtil> staticMock;

    /**
     * Common collaborators used in the tests.
     */
    private Context context;

    private URL url;

    private ConfigurationWatchList cwl;

    @BeforeEach
    void setupBeforeEach() {
        context = mock(Context.class);
        url = mock(URL.class);
        cwl = mock(ConfigurationWatchList.class);
        staticMock = mockStatic(ConfigurationWatchListUtil.class, Mockito.CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        if (staticMock != null) {
            staticMock.close();
        }
    }

    @Test
    void whenConfigurationWatchListIsNull_addWarnIsInvoked() {
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(null);
        ConfigurationWatchListUtil.addToWatchList(context, url);
        staticMock.verify(() -> ConfigurationWatchListUtil.addWarn(context, "Null ConfigurationWatchList. Cannot add " + url));
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(any(), any()), never());
        verifyNoInteractions(cwl);
    }

    @Test
    void whenConfigurationWatchListIsPresent_addInfoAndDelegateAreInvoked() {
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        ConfigurationWatchListUtil.addToWatchList(context, url);
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(context, "Adding [" + url + "] to configuration watch list."));
        verify(cwl, times(1)).addToWatchList(url);
    }

    @Test
    void whenConfigurationWatchListIsNull_andUrlIsNull_addWarnContainsNullUrl() {
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(null);
        ConfigurationWatchListUtil.addToWatchList(context, null);
        staticMock.verify(() -> ConfigurationWatchListUtil.addWarn(context, "Null ConfigurationWatchList. Cannot add null"));
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(any(), any()), never());
    }

    @Test
    void whenContextIsNull_getConfigurationWatchListThrowsNPE() {
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(null)).thenThrow(new NullPointerException("context is null"));
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addToWatchList(null, url));
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(any(), any()), never());
        staticMock.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
        verifyNoInteractions(cwl);
    }

    @Test
    void whenConfigurationWatchListThrowsRuntimeException_exceptionPropagates() {
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        doThrow(new RuntimeException("boom")).when(cwl).addToWatchList(url);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addToWatchList(context, url));
        assertEquals("boom", ex.getMessage());
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(context, "Adding [" + url + "] to configuration watch list."));
        staticMock.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
    }

    @Test
    void loggingOrder_isInfoBeforeWatchListAdd() {
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        ConfigurationWatchListUtil.addToWatchList(context, url);
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(context, "Adding [" + url + "] to configuration watch list."));
        verify(cwl).addToWatchList(url);
    }

    @Test
    void urlWithSpecialCharacters_isLoggedCorrectly() throws Exception {
        URL specialUrl = new URL("http://example.com/config%20space.xml");
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        ConfigurationWatchListUtil.addToWatchList(context, specialUrl);
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(context, "Adding [" + specialUrl + "] to configuration watch list."));
        verify(cwl).addToWatchList(specialUrl);
    }

    @Test
    void urlWithEmptyPath_fileScheme_isHandled() throws Exception {
        URL emptyPathUrl = new URL("file:/");
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        ConfigurationWatchListUtil.addToWatchList(context, emptyPathUrl);
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(context, "Adding [" + emptyPathUrl + "] to configuration watch list."));
        verify(cwl).addToWatchList(emptyPathUrl);
    }

    @Test
    void whenContextAndUrlAreBothNull_NullPointerExceptionIsThrown() {
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(null)).thenThrow(new NullPointerException("context is null"));
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addToWatchList(null, null));
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(any(), any()), never());
        staticMock.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
        verifyNoInteractions(cwl);
    }

    @Test
    void getConfigurationWatchListThrowsIllegalStateException_propagates() {
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addToWatchList(context, url));
        assertEquals("boom", ex.getMessage());
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(any(), any()), never());
        staticMock.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
        verifyNoInteractions(cwl);
    }

    @Test
    void addWarnThrowsRuntimeException_propagatesWhenWatchListIsNull() {
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(null);
        staticMock.when(() -> ConfigurationWatchListUtil.addWarn(eq(context), anyString())).thenThrow(new RuntimeException("addWarn failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addToWatchList(context, url));
        assertEquals("addWarn failed", ex.getMessage());
        staticMock.verify(() -> ConfigurationWatchListUtil.addWarn(context, "Null ConfigurationWatchList. Cannot add " + url));
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(any(), any()), never());
        verifyNoInteractions(cwl);
    }

    @Test
    void whenConfigurationWatchListIsPresent_andUrlIsNull_addInfoShowsNullAndDelegatesNull() {
        staticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        ConfigurationWatchListUtil.addToWatchList(context, null);
        staticMock.verify(() -> ConfigurationWatchListUtil.addInfo(context, "Adding [null] to configuration watch list."));
        verify(cwl).addToWatchList(null);
        staticMock.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
    }
}
