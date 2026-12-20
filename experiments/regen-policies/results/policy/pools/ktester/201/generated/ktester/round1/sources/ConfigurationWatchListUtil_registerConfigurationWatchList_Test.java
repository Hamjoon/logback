package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_registerConfigurationWatchList_Test {

    @Mock
    Context mockContext;

    @Mock
    ConfigurationWatchList mockCwl;

    /**
     * Supplies a few combinations for the parameterized test.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> standardCasesProvider() {
        Context ctx1 = mock(Context.class);
        Context ctx2 = mock(Context.class);
        ConfigurationWatchList cw1 = mock(ConfigurationWatchList.class);
        ConfigurationWatchList cw2 = mock(ConfigurationWatchList.class);
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(ctx1, cw1), org.junit.jupiter.params.provider.Arguments.of(ctx2, cw2));
    }

    @Test
    void shouldPutConfigurationWatchListIntoContext() {
        // GIVEN a Context that records put/get operations in a simple map
        Context ctx = mock(Context.class);
        Map<String, Object> store = new HashMap<>();
        doAnswer(invocation -> {
            store.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(ctx).putObject(anyString(), any());
        when(ctx.getObject(anyString())).thenAnswer(invocation -> store.get(invocation.getArgument(0)));
        // WHEN
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, mockCwl);
        // THEN the CWL is stored under the proper key
        assertSame(mockCwl, ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "The watch list should be stored under CONFIGURATION_WATCH_LIST");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldThrowNpeWhenContextIsNull() {
        // GIVEN a null Context
        Context nullContext = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.registerConfigurationWatchList(nullContext, mockCwl), "Calling with a null Context must throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldAcceptNullWatchListAndStoreIt() {
        // GIVEN a Context that records state
        Context ctx = mock(Context.class);
        Map<String, Object> store = new HashMap<>();
        doAnswer(invocation -> {
            store.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(ctx).putObject(anyString(), any());
        when(ctx.getObject(anyString())).thenAnswer(invocation -> store.get(invocation.getArgument(0)));
        // WHEN
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, null);
        // THEN a null value is stored (clearing any previous entry)
        assertNull(ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "The stored value should be null after registration with a null watch list");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldOverwriteExistingWatchList() {
        // GIVEN a Context already containing a different watch list
        ConfigurationWatchList oldCwl = mock(ConfigurationWatchList.class);
        Context ctx = mock(Context.class);
        Map<String, Object> store = new HashMap<>();
        store.put(CoreConstants.CONFIGURATION_WATCH_LIST, oldCwl);
        doAnswer(invocation -> {
            store.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(ctx).putObject(anyString(), any());
        when(ctx.getObject(anyString())).thenAnswer(invocation -> store.get(invocation.getArgument(0)));
        // WHEN we register a new watch list
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, mockCwl);
        // THEN the old entry is replaced
        assertSame(mockCwl, ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "The new watch list should replace the old one");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldPropagateIllegalStateExceptionFromContext() {
        // GIVEN a Context that throws IllegalStateException on putObject
        Context explodingCtx = mock(Context.class);
        doThrow(new IllegalStateException("boom")).when(explodingCtx).putObject(anyString(), any());
        // WHEN / THEN the exception bubbles up
        assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.registerConfigurationWatchList(explodingCtx, mockCwl), "IllegalStateException should propagate unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldLeaveReferenceUnchangedWhenSameWatchListRegisteredAgain() {
        // GIVEN a Context that already contains the exact same CWL instance
        Context ctx = mock(Context.class);
        Map<String, Object> store = new HashMap<>();
        store.put(CoreConstants.CONFIGURATION_WATCH_LIST, mockCwl);
        doAnswer(invocation -> {
            store.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(ctx).putObject(anyString(), any());
        when(ctx.getObject(anyString())).thenAnswer(invocation -> store.get(invocation.getArgument(0)));
        // WHEN we register the same instance again
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, mockCwl);
        // THEN the reference is still the same (no accidental cloning)
        assertSame(mockCwl, ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "The stored reference should remain unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldNotAffectOtherContextEntries() {
        // GIVEN a Context with an unrelated entry
        Context ctx = mock(Context.class);
        Map<String, Object> store = new HashMap<>();
        Object otherObject = new Object();
        store.put("other.key", otherObject);
        store.put(CoreConstants.CONFIGURATION_WATCH_LIST, null);
        doAnswer(invocation -> {
            store.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(ctx).putObject(anyString(), any());
        when(ctx.getObject(anyString())).thenAnswer(invocation -> store.get(invocation.getArgument(0)));
        // WHEN we register a new watch list
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, mockCwl);
        // THEN the unrelated entry stays untouched
        assertSame(otherObject, ctx.getObject("other.key"), "Unrelated context entries must remain unchanged");
        assertSame(mockCwl, ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "The watch list entry must be updated");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldInvokePutObjectExactlyOnceWithCorrectArguments() {
        // GIVEN a spy Context (real methods are not needed, we only verify interaction)
        Context spyContext = spy(Context.class);
        // WHEN
        ConfigurationWatchListUtil.registerConfigurationWatchList(spyContext, mockCwl);
        // THEN
        verify(spyContext, times(1)).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), eq(mockCwl));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldReplaceNullWatchListWithNonNull() {
        // GIVEN a Context where the key exists but maps to null
        Context ctx = mock(Context.class);
        Map<String, Object> store = new HashMap<>();
        store.put(CoreConstants.CONFIGURATION_WATCH_LIST, null);
        doAnswer(invocation -> {
            store.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(ctx).putObject(anyString(), any());
        when(ctx.getObject(anyString())).thenAnswer(invocation -> store.get(invocation.getArgument(0)));
        // WHEN we register a non‑null watch list
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, mockCwl);
        // THEN the null is replaced
        assertSame(mockCwl, ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST), "Null entry should be replaced by the supplied watch list");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldPropagateRuntimeExceptionFromContext() {
        // GIVEN a Context that throws a generic RuntimeException on putObject
        Context explodingCtx = mock(Context.class);
        doThrow(new RuntimeException("generic failure")).when(explodingCtx).putObject(anyString(), any());
        // WHEN / THEN the exception propagates
        assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.registerConfigurationWatchList(explodingCtx, mockCwl), "RuntimeException should propagate unchanged");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] context={0}, watchList={1}")
    @MethodSource("standardCasesProvider")
    void parameterizedStandardCase(Context ctx, ConfigurationWatchList cwl) {
        // GIVEN a context that records state (same helper as earlier)
        Map<String, Object> store = new HashMap<>();
        doAnswer(invocation -> {
            store.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(ctx).putObject(anyString(), any());
        when(ctx.getObject(anyString())).thenAnswer(invocation -> store.get(invocation.getArgument(0)));
        // WHEN
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);
        // THEN
        assertSame(cwl, ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST));
    }
}
