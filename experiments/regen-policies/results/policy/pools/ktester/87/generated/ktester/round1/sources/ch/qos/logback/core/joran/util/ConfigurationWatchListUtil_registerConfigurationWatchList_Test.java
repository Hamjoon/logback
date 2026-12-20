package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.ContextBase;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_registerConfigurationWatchList_Test {

    @Mock
    private Context mockContext;

    @Mock
    private ConfigurationWatchList mockCwl;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the mocks to avoid cross‑test interference
        reset(mockContext, mockCwl);
        // Close the Mockito session
        mocks.close();
    }

    @Test
    void registerConfigurationWatchList_shouldPutCwlIntoContext() {
        // given – the mocks are already prepared by @Mock annotations
        // when
        ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, mockCwl);
        // then – verify that the context received the correct key/value pair
        verify(mockContext, times(1)).putObject(CoreConstants.CONFIGURATION_WATCH_LIST, mockCwl);
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    void registerConfigurationWatchList_withNullCwl_putsNullValue() {
        // when
        ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, null);
        // then
        verify(mockContext, times(1)).putObject(CoreConstants.CONFIGURATION_WATCH_LIST, null);
    }

    @Test
    void registerConfigurationWatchList_withNullContext_throwsNPE() {
        // given
        Context nullContext = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.registerConfigurationWatchList(nullContext, mockCwl));
    }

    @Test
    void registerConfigurationWatchList_overwritesExistingWatchList() {
        // Use a real ContextBase to avoid having to stub map behaviour manually
        ContextBase realContext = new ContextBase();
        // pre‑populate with an old watch list
        ConfigurationWatchList oldCwl = new ConfigurationWatchList();
        realContext.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, oldCwl);
        // new watch list that should replace the old one
        ConfigurationWatchList newCwl = new ConfigurationWatchList();
        // when
        ConfigurationWatchListUtil.registerConfigurationWatchList(realContext, newCwl);
        // then – the stored instance must be the new one
        assertSame(newCwl, realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "The watch list should be overwritten with the new instance");
    }

    @Test
    void registerConfigurationWatchList_contextRetainsUnrelatedEntries() {
        // Use a real ContextBase to verify that unrelated keys are untouched
        ContextBase realContext = new ContextBase();
        realContext.putObject("someOtherKey", "originalValue");
        ConfigurationWatchList newCwl = new ConfigurationWatchList();
        // when
        ConfigurationWatchListUtil.registerConfigurationWatchList(realContext, newCwl);
        // then – unrelated entry stays the same
        assertEquals("originalValue", realContext.getObject("someOtherKey"), "Unrelated context entries must remain unchanged");
        // and the watch‑list entry is correctly stored
        assertSame(newCwl, realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "The supplied ConfigurationWatchList must be stored under the correct key");
    }

    @Test
    void registerConfigurationWatchList_putObjectThrowsRuntimeException_propagates() {
        // Simulate a Context implementation that throws an IllegalStateException
        doThrow(new IllegalStateException("boom")).when(mockContext).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), any());
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, new ConfigurationWatchList()));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void registerConfigurationWatchList_realContextBaseWorks() {
        // This test validates behaviour with the production ContextBase class
        ContextBase realContext = new ContextBase();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        // when
        ConfigurationWatchListUtil.registerConfigurationWatchList(realContext, cwl);
        // then
        assertSame(cwl, realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "ContextBase should store the supplied ConfigurationWatchList without error");
    }

    @Test
    void registerConfigurationWatchList_putObjectThrowsIllegalArgumentExceptionForNullCwl_propagates() {
        // Mock putObject to reject null values
        doThrow(new IllegalArgumentException("null not allowed")).when(mockContext).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), isNull());
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, null));
        assertEquals("null not allowed", ex.getMessage());
    }

    @Test
    void registerConfigurationWatchList_putObjectThrowsUnsupportedOperationException_readOnlyContext() {
        // Simulate a read‑only Context that throws on any putObject call
        doThrow(new UnsupportedOperationException("read‑only")).when(mockContext).putObject(anyString(), any());
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, new ConfigurationWatchList()));
        assertEquals("read‑only", ex.getMessage());
    }
}
