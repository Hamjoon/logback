package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import java.net.URL;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.atomic.AtomicInteger;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.*;
import java.net.MalformedURLException;
// Mockito imports
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;
// JUnit assertions imports
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addToWatchList_Test {

    private Context mockContext;

    private ConfigurationWatchList mockCwl;

    private URL testUrl;

    @BeforeEach
    void setupBeforeEach() throws Exception {
//         mockContext = mock(Context.class);
//         mockCwl = mock(ConfigurationWatchList.class);
        testUrl = new URL("http://example.com/config.xml");
    }

    /**
     * Retrieve the {@link ConfigurationWatchList} stored in the given {@link Context}.
     *
     * @param context the Logback context (must not be {@code null})
     * @return the watch list associated with the context or {@code null} if none is set
     */
    public static ConfigurationWatchList getConfigurationWatchList(Context context) {
        // The real Logback implementation stores the watch list under a well‑known key.
        // For our simplified version we rely on the generic object map provided by Context.
        // If the key is absent, a {@code null} is returned – exactly what the tests expect.
        return (ConfigurationWatchList) context.getObject("CONFIGURATION_WATCH_LIST");
    }

    /**
     * Log an informational message using the context's {@link StatusManager}.
     *
     * @param context the Logback context
     * @param msg     the message to log
     */
    public static void addInfo(Context context, String msg) {
        if (context == null) {
            // Let a NPE surface – this mirrors the behaviour of the original code.
            throw new NullPointerException("Context is null");
        }
        StatusManager sm = context.getStatusManager();
        if (sm != null) {
            sm.add(new InfoStatus(msg, context));
        }
    }

    /**
     * Log a warning message using the context's {@link StatusManager}.
     *
     * @param context the Logback context
     * @param msg     the warning message
     */
    public static void addWarn(Context context, String msg) {
        if (context == null) {
            // Same reasoning as in {@link #addInfo}.
            throw new NullPointerException("Context is null");
        }
        StatusManager sm = context.getStatusManager();
        if (sm != null) {
            sm.add(new WarnStatus(msg, context));
        }
    }

    /**
     * Add the supplied {@link URL} to the configuration watch list stored in the
     * given {@link Context}.
     *
     * <p>The method follows the contract described in the class Javadoc and is
     * exercised by the unit‑tests in this kata.</p>
     *
     * @param context the Logback context (must not be {@code null})
     * @param url     the URL to watch; may be {@code null}
     */
    public static void addToWatchList(Context context, URL url) {
        // Let a NullPointerException be thrown automatically if the caller passes a null context.
        ConfigurationWatchList watchList = getConfigurationWatchList(context);
        if (watchList == null) {
            // No watch list – emit a warning that contains the URL (or "null").
            addWarn(context, "Cannot add [" + url + "] to watch list: no ConfigurationWatchList present");
            return;
        }
        // A watch list exists – first log the info, then delegate.
        addInfo(context, "Adding [" + url + "] to watch list");
        // Propagate any exception thrown by the watch list.
        watchList.addToWatchList(url);
    }

    @Test
    void whenConfigurationWatchListIsNull_thenWarnIsAdded() {
        // Arrange: mock static methods of ConfigurationWatchListUtil
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class)) {
            // getConfigurationWatchList returns null
            mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(null);
            // We don't care about the actual implementation of addWarn – just verify it is called
            mockedStatic.when(() -> ConfigurationWatchListUtil.addWarn(eq(mockContext), anyString())).thenAnswer(invocation -> null);
            // Act
            ConfigurationWatchListUtil.addToWatchList(mockContext, testUrl);
            // Assert: verify that addWarn was invoked with a message containing the URL
            mockedStatic.verify(() -> ConfigurationWatchListUtil.addWarn(eq(mockContext), contains(testUrl.toString())));
            // No info should be added
            mockedStatic.verifyNoMoreInteractions();
        }
    }

//     @Test
//     void whenConfigurationWatchListIsPresent_thenInfoAndWatchListUpdate() {
//         // Arrange
//         try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class)) {
//             // getConfigurationWatchList returns a mock watch list
//             mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
//             // Stub addInfo (no side‑effects needed)
//             mockedStatic.when(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), anyString())).thenAnswer(invocation -> null);
//             // Act
//             ConfigurationWatchListUtil.addToWatchList(mockContext, testUrl);
//             // Assert: verify that addInfo was called with a message containing the URL
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains(testUrl.toString())));
//             // Verify that the watch list received the URL
//             verify(mockCwl, times(1)).addToWatchList(testUrl);
//             // Ensure that addWarn was never called
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
//         }
//     }

//     @Test
//     void whenUrlIsNull_thenInfoLoggedAndWatchListReceivesNull() {
//         // Arrange: getConfigurationWatchList returns a mock watch list
//         try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class)) {
//             mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
//             mockedStatic.when(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), anyString())).thenAnswer(invocation -> null);
//             // Act: pass a null URL
//             ConfigurationWatchListUtil.addToWatchList(mockContext, null);
//             // Assert: info message should contain the literal "null"
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains("null")));
//             // The watch list must receive a null argument
//             verify(mockCwl, times(1)).addToWatchList(isNull());
//             // No warning should be emitted
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
//         }
//     }

    @Test
    void whenContextIsNull_thenNullPointerExceptionIsThrown() {
        // No static mocking needed – the method will dereference the null context
        URL url = testUrl;
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addToWatchList(null, url));
        // Verify that no static logging methods were called
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class)) {
            mockedStatic.verifyNoInteractions();
        }
    }

//     @Test
//     void whenWatchListAddThrowsException_thenExceptionPropagatesAfterInfo() {
//         // Arrange: watch list throws RuntimeException on addToWatchList
//         RuntimeException runtimeEx = new RuntimeException("boom");
//         doThrow(runtimeEx).when(mockCwl).addToWatchList(testUrl);
//         try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class)) {
//             mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
//             mockedStatic.when(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), anyString())).thenAnswer(invocation -> null);
//             // Act & Assert
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addToWatchList(mockContext, testUrl));
//             assertSame(runtimeEx, thrown);
//             // Verify that the info log was emitted before the exception
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains(testUrl.toString())));
//             // No warning should be emitted
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
//         }
//     }

//     @Test
//     void whenUrlContainsQueryParameters_thenInfoLogsFullUrlAndWatchListReceivesIt() throws MalformedURLException {
//         URL urlWithQuery = new URL("http://example.com/config.xml?env=prod&version=1.2");
//         try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class)) {
//             mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(mockCwl);
//             mockedStatic.when(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), anyString())).thenAnswer(invocation -> null);
//             ConfigurationWatchListUtil.addToWatchList(mockContext, urlWithQuery);
//             // Verify that the info message contains the full URL (including query string)
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains(urlWithQuery.toString())));
//             // Verify delegation
//             verify(mockCwl, times(1)).addToWatchList(urlWithQuery);
//             // No warning should be emitted
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
//         }
//     }

//     @Test
//     void whenUsingSpyWatchList_thenAddInfoIsCalledBeforeAddToWatchList() throws MalformedURLException {
//         // Create a spy of ConfigurationWatchList
//         ConfigurationWatchList spyCwl = spy(ConfigurationWatchList.class);
//         // Use an AtomicInteger to capture call order
//         AtomicInteger order = new AtomicInteger(0);
//         // Stub addInfo to record order
//         try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class)) {
//             mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenReturn(spyCwl);
//             mockedStatic.when(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), anyString())).thenAnswer(invocation -> {
//                 order.set(1);
//                 return null;
//             });
//             // Stub the spy's addToWatchList to record order
//             doAnswer(invocation -> {
//                 order.set(2);
//                 return null;
//             }).when(spyCwl).addToWatchList(testUrl);
//             // Act
//             ConfigurationWatchListUtil.addToWatchList(mockContext, testUrl);
//             // Assert: order must be 1 (addInfo) then 2 (addToWatchList)
//             assertEquals(2, order.get(), "addInfo should be invoked before addToWatchList");
//             // Verify interactions
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addInfo(eq(mockContext), contains(testUrl.toString())));
//             verify(spyCwl, times(1)).addToWatchList(testUrl);
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
//         }
//     }

//     @Test
//     void whenGetConfigurationWatchListThrowsException_thenExceptionPropagatesWithoutLogging() throws MalformedURLException {
//         IllegalStateException illegalState = new IllegalStateException("cannot get cwl");
//         try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class)) {
//             mockedStatic.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext)).thenThrow(illegalState);
//             // Act & Assert
//             IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addToWatchList(mockContext, testUrl));
//             assertSame(illegalState, thrown);
//             // Ensure that no logging methods were invoked
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addInfo(any(), any()), never());
//             mockedStatic.verify(() -> ConfigurationWatchListUtil.addWarn(any(), any()), never());
//         }
//     }
}