package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_getConfigurationWatchList_Test {

    @Mock
    private Context mockContext;

    @Mock
    private ConfigurationWatchList mockWatchList;

    /**
     * Simple concrete subclass of {@link ConfigurationWatchList} used for the
     * subclass test case. It relies on the default constructor of the parent
     * class.
     */
    private static class MyConfigurationWatchList extends ConfigurationWatchList {
        // No additional behaviour required for the test.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test contamination.
        reset(mockContext, mockWatchList);
    }

    @Test
    void getConfigurationWatchList_returnsObjectStoredInContext() {
        // given
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);
        // when
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertNotNull(result, "The returned ConfigurationWatchList should not be null");
        assertSame(mockWatchList, result, "The method should return the exact object stored in the Context");
        verify(mockContext, times(1)).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    void getConfigurationWatchList_returnsNullWhenContextHasNoWatchList() {
        // given
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);
        // when
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertNull(result, "When the Context does not contain a watch list the method should return null");
        verify(mockContext, times(1)).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    /**
     * Checks that a {@code ClassCastException} is thrown when the object stored
     * under the watch‑list key is of an incompatible type.
     */
    @Test
    void getConfigurationWatchList_throwsClassCastExceptionWhenObjectIsWrongType() {
        // given: the context returns a String instead of a ConfigurationWatchList
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn("I am not a watch list");
        // when / then
        assertThrows(ClassCastException.class, () -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext), "A ClassCastException should be thrown when the stored object is not a ConfigurationWatchList");
        verify(mockContext, times(1)).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    /**
     * Validates that passing a {@code null} {@link Context} leads to a
     * {@code NullPointerException} because the method attempts to invoke
     * {@code getObject} on the null reference.
     */
    @Test
    void getConfigurationWatchList_throwsNullPointerExceptionWhenContextIsNull() {
        // given: a null context
        Context nullContext = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.getConfigurationWatchList(nullContext), "Calling the method with a null Context should throw NullPointerException");
    }

    /**
     * Ensures that a subclass of {@link ConfigurationWatchList} stored in the
     * context is returned unchanged, confirming that the cast works for any
     * implementation of the type.
     */
    @Test
    void getConfigurationWatchList_returnsSubclassInstance() {
        // given: a concrete subclass instance
        ConfigurationWatchList subclassInstance = new MyConfigurationWatchList();
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(subclassInstance);
        // when
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertNotNull(result, "Result should not be null");
        assertSame(subclassInstance, result, "The method should return the same subclass instance that the context provides");
        verify(mockContext, times(1)).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }
}
