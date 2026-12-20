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
    Context // Mocked Context used in all tests
    mockContext;

    /**
     * A concrete subclass of {@link ConfigurationWatchList} used to verify that
     * the method returns the exact instance even when it is a subclass.
     */
    private static class SubCWL extends ConfigurationWatchList {

        SubCWL(Context ctx) {
            // ConfigurationWatchList has a no‑arg constructor
            super();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock automatically via the @Mock annotation.
        // Reset mock to a clean state before each test.
        reset(mockContext);
    }

    @Test
    void shouldReturnConfigurationWatchListWhenPresent() {
        // GIVEN a Context that returns a ConfigurationWatchList under the expected key
        ConfigurationWatchList expectedCwl = mock(ConfigurationWatchList.class);
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(expectedCwl);
        // WHEN the utility method is invoked
        ConfigurationWatchList actualCwl = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // THEN the exact same instance is returned
        assertSame(expectedCwl, actualCwl, "The returned ConfigurationWatchList should be the one stored in the Context");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    void shouldReturnNullWhenContextHasNoEntry() {
        // GIVEN a Context that returns null for the watch‑list key
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);
        // WHEN the utility method is invoked
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // THEN null is propagated
        assertNull(result, "When the Context does not contain a ConfigurationWatchList the method should return null");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    void shouldThrowClassCastExceptionWhenStoredObjectIsOfWrongType() {
        // GIVEN a Context that returns an object of an unrelated type
        Object wrongType = new Object();
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(wrongType);
        // WHEN / THEN a ClassCastException must be thrown
        assertThrows(ClassCastException.class, () -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext), "A ClassCastException is expected when the stored object cannot be cast to ConfigurationWatchList");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenContextIsNull() {
        // GIVEN a null Context reference
        Context nullContext = null;
        // WHEN / THEN a NullPointerException is expected because the method dereferences the argument
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.getConfigurationWatchList(nullContext), "Passing a null Context should result in a NullPointerException");
    }

    @Test
    void shouldReturnSubclassInstanceWhenStoredInContext() {
        // GIVEN a Context that stores an instance of a subclass of ConfigurationWatchList
        SubCWL subclassInstance = new SubCWL(mockContext);
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(subclassInstance);
        // WHEN the utility method is called
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // THEN the exact subclass instance is returned (polymorphic behaviour)
        assertSame(subclassInstance, result, "The method should return the subclass instance stored in the Context");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    void shouldPropagateRuntimeExceptionFromContext() {
        // GIVEN a Context whose getObject method throws an IllegalStateException
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenThrow(new IllegalStateException("boom"));
        // WHEN / THEN the IllegalStateException propagates unchanged
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext), "Exceptions from Context#getObject must not be swallowed");
        assertEquals("boom", thrown.getMessage());
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }
}
