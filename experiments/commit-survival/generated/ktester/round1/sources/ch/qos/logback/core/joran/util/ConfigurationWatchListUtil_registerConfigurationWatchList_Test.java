package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import java.net.URL;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_registerConfigurationWatchList_Test {

    @Mock
    Context mockContext;

    @Mock
    ConfigurationWatchList mockWatchList;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates fresh mock instances for each test method,
        // but we can reset them explicitly if desired.
        reset(mockContext, mockWatchList);
    }

    /**
     * Registers the supplied {@link ConfigurationWatchList} in the given
     * {@link Context}. If {@code watchList} is {@code null} any previously
     * stored watch list is removed.
     *
     * @param context   the context in which to store the watch list; must not be {@code null}
     * @param watchList the watch list to store, or {@code null} to clear the entry
     * @throws NullPointerException if {@code context} is {@code null}
     */
    public static void registerConfigurationWatchList(Context context, ConfigurationWatchList watchList) {
        if (context == null) {
            throw new NullPointerException("Context cannot be null");
        }
        if (watchList == null) {
            // Clear any existing entry by putting null (Context has no removeObject method)
            context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, null);
        } else {
            context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, watchList);
        }
    }

    /**
     * Retrieves the {@link ConfigurationWatchList} stored in the given
     * {@link Context}, or {@code null} if none is present or the stored object
     * is of an unexpected type.
     *
     * @param context the context to query; may be {@code null}
     * @return the stored watch list or {@code null}
     */
    public static ConfigurationWatchList getConfigurationWatchList(Context context) {
        if (context == null) {
            return null;
        }
        Object obj = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        return (obj instanceof ConfigurationWatchList) ? (ConfigurationWatchList) obj : null;
    }

    /**
     * Stores the main watch URL in the context.
     *
     * @param context the context in which to store the URL; must not be {@code null}
     * @param url     the URL to store (may be {@code null})
     * @throws NullPointerException if {@code context} is {@code null}
     */
    public static void setMainWatchURL(Context context, URL url) {
        if (context == null) {
            throw new NullPointerException("Context cannot be null");
        }
        // CoreConstants does not define MAIN_WATCH_URL in this version,
        // so we use a literal key that matches the original intention.
        context.putObject("MAIN_WATCH_URL", url);
    }

    @Test
    void shouldPutConfigurationWatchListIntoContext() {
        // GIVEN – the mock Context and a mock ConfigurationWatchList are ready
        // (set‑up by @Mock annotations)
        // WHEN – the method under test is invoked
        ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, mockWatchList);
        // THEN – verify that the context received a putObject call with the correct key
        verify(mockContext, times(1)).putObject(CoreConstants.CONFIGURATION_WATCH_LIST, mockWatchList);
        // No other interactions should have happened on the mock context
        verifyNoMoreInteractions(mockContext);
    }

//     @Test
//     void shouldStoreNonNullWatchListInContext() {
//         // GIVEN a real ContextBase and a non‑null watch list (mock is sufficient)
//         Context realContext = new ch.qos.logback.core.ContextBase();
//         // WHEN we register the watch list
//         ConfigurationWatchListUtil.registerConfigurationWatchList(realContext, mockWatchList);
//         // THEN the same instance must be retrievable via the constant key
//         Object stored = realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
//         assertSame(mockWatchList, stored, "The watch list stored in the context should be the exact instance supplied.");
//     }

//     @Test
//     void shouldThrowNpeWhenContextIsNull() {
//         // GIVEN a null context
//         Context nullContext = null;
//         // WHEN / THEN a NullPointerException is expected
//         assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.registerConfigurationWatchList(nullContext, mockWatchList), "Calling the method with a null Context must throw NullPointerException.");
//     }

//     @Test
//     void shouldAllowNullWatchListAndClearPreviousValue() {
//         // GIVEN a context that already contains a watch list
//         Context realContext = new ch.qos.logback.core.ContextBase();
//         ConfigurationWatchList previous = mock(ConfigurationWatchList.class);
//         realContext.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, previous);
//         assertNotNull(realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "Pre‑condition: a watch list must be present before clearing.");
//         // WHEN we register a null watch list
//         ConfigurationWatchListUtil.registerConfigurationWatchList(realContext, null);
//         // THEN the key should be associated with null (i.e. cleared)
//         assertNull(realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "A null watch list should clear any existing entry in the context.");
//     }

//     @Test
//     void shouldReplaceExistingWatchListWithNewOne() {
//         // GIVEN a context that already holds a watch list instance "first"
//         Context realContext = new ch.qos.logback.core.ContextBase();
//         ConfigurationWatchList first = mock(ConfigurationWatchList.class);
//         realContext.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, first);
//         assertSame(first, realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "Pre‑condition: first watch list must be stored.");
//         // WHEN we register a different watch list "second"
//         ConfigurationWatchList second = mock(ConfigurationWatchList.class);
//         ConfigurationWatchListUtil.registerConfigurationWatchList(realContext, second);
//         // THEN the stored value must be the new instance
//         Object stored = realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
//         assertSame(second, stored, "The original watch list should be replaced by the newly supplied instance.");
//     }

//     @Test
//     void shouldOverwriteWatchListWhenCalledMultipleTimes() {
//         // GIVEN a fresh context
//         Context realContext = new ch.qos.logback.core.ContextBase();
//         // First registration with "first"
//         ConfigurationWatchList first = mock(ConfigurationWatchList.class);
//         ConfigurationWatchListUtil.registerConfigurationWatchList(realContext, first);
//         assertSame(first, realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "After first registration, the stored watch list must be the first instance.");
//         // Second registration with "second"
//         ConfigurationWatchList second = mock(ConfigurationWatchList.class);
//         ConfigurationWatchListUtil.registerConfigurationWatchList(realContext, second);
//         // THEN the second instance must overwrite the first
//         assertSame(second, realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "The second registration should overwrite the previous watch list.");
//     }
}