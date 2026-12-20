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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(Lifecycle.PER_CLASS)
class ConfigurationWatchListUtil_getConfigurationWatchList_Test {

    @Mock
    Context mockContext;

    @Mock
    ConfigurationWatchList mockWatchList;

    /**
     * Simple subclass used for the “subclass handling” test.
     */
    static class SubConfigurationWatchList extends ConfigurationWatchList {

        // The real ConfigurationWatchList has a protected no‑arg constructor.
        public SubConfigurationWatchList() {
            super();
        }
    }

    /* -------------------------------------------------------------
     *  Parameterized test that groups the three simple scenarios
     *  (present, absent, wrong type) – demonstrates use of MethodSource.
     * ------------------------------------------------------------- */
    Stream<Arguments> simpleScenarios() {
        return Stream.of(Arguments.of("present", (Function<Context, Object>) ctx -> {
            when(ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);
            return mockWatchList;
        }, null), Arguments.of("absent", (Function<Context, Object>) ctx -> {
            when(ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);
            return null;
        }, null), Arguments.of("wrongType", (Function<Context, Object>) ctx -> {
            when(ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(new Object());
            return ClassCastException.class;
        }, ClassCastException.class));
    }

    @Test
    void getConfigurationWatchList_returnsWatchListWhenPresent() {
        // given
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);
        // when
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertSame(mockWatchList, result, "The method should return the ConfigurationWatchList stored in the Context");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    void getConfigurationWatchList_returnsNullWhenNotPresent() {
        // given
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);
        // when
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertNull(result, "When the Context does not contain a watch list, the method should return null");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    void getConfigurationWatchList_throwsClassCastExceptionWhenWrongType() {
        // given
        Object wrongType = new Object();
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(wrongType);
        // when / then
        assertThrows(ClassCastException.class, () -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext), "A ClassCastException should be thrown if the object stored under the key is not a ConfigurationWatchList");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    @DisplayName("Context#getObject throws a RuntimeException – the exception must propagate")
    void getConfigurationWatchList_propagatesRuntimeExceptionFromContext() {
        // given
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenThrow(new RuntimeException("boom"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext), "The RuntimeException from Context#getObject should propagate");
        assertEquals("boom", ex.getMessage());
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    @DisplayName("Passing a null Context should result in NullPointerException")
    void getConfigurationWatchList_nullContextThrowsNPE() {
        // when / then
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.getConfigurationWatchList(null), "Calling the method with a null Context must throw NullPointerException");
    }

    @Test
    @DisplayName("A subclass of ConfigurationWatchList stored in the Context is returned unchanged")
    void getConfigurationWatchList_returnsSubclassInstance() {
        // given
        SubConfigurationWatchList subclassInstance = new SubConfigurationWatchList();
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(subclassInstance);
        // when
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertSame(subclassInstance, result, "The exact subclass instance stored in the Context must be returned");
        assertTrue(result instanceof SubConfigurationWatchList, "Returned instance should still be recognised as the subclass");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    @DisplayName("A dynamic‑proxy implementing ConfigurationWatchList is returned correctly")
    void getConfigurationWatchList_returnsProxyInstance() {
        // given – create a proxy that implements ConfigurationWatchList
        InvocationHandler handler = (proxy, method, args) -> {
            // simple stub: return default values for any method
            if (method.getReturnType().isPrimitive()) {
                return 0;
            }
            return null;
        };
        ConfigurationWatchList proxyInstance = (ConfigurationWatchList) Proxy.newProxyInstance(ConfigurationWatchList.class.getClassLoader(), new Class[] { ConfigurationWatchList.class }, handler);
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(proxyInstance);
        // when
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertSame(proxyInstance, result, "The proxy instance stored in the Context must be returned unchanged");
        assertTrue(Proxy.isProxyClass(result.getClass()), "Returned object should be recognised as a dynamic proxy");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    @DisplayName("Idempotent retrieval – successive calls return the same instance")
    void getConfigurationWatchList_idempotentRetrieval() {
        // given
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);
        // when – first call
        ConfigurationWatchList first = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // when – second call
        ConfigurationWatchList second = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertSame(mockWatchList, first, "First call should return the stored watch list");
        assertSame(mockWatchList, second, "Second call should return the same instance");
        verify(mockContext, times(2)).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    @DisplayName("Context returns a watch list first, then null – method reflects current state")
    void getConfigurationWatchList_changesOverTime() {
        // given – first call returns watch list, second call returns null
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(// first invocation
        mockWatchList).thenReturn(// second invocation
        null);
        // when – first invocation
        ConfigurationWatchList first = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // when – second invocation
        ConfigurationWatchList second = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertSame(mockWatchList, first, "First call should return the watch list");
        assertNull(second, "Second call should reflect the updated (null) state");
        verify(mockContext, times(2)).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    @DisplayName("Context holds extra unrelated keys – only the correct key is used")
    void getConfigurationWatchList_ignoresOtherKeys() {
        // given – the correct key returns a watch list; another key is never queried
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);
        // when
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertSame(mockWatchList, result, "Method must return the instance bound to CoreConstants.CONFIGURATION_WATCH_LIST, ignoring other keys");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        // No interaction with the unrelated key should have occurred
        verify(mockContext, never()).getObject("someOtherKey");
    }

    @ParameterizedTest(name = "Simple scenario: {0}")
    @MethodSource("simpleScenarios")
    void getConfigurationWatchList_parameterizedSimpleScenarios(String name, java.util.function.Function<Context, Object> setup, Class<? extends Throwable> expectedException) {
        // arrange
        setup.apply(mockContext);
        if (expectedException == null) {
            // act
            ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
            // assert
            if ("present".equals(name)) {
                assertSame(mockWatchList, result);
            } else {
                assertNull(result);
            }
        } else {
            // act / assert
            assertThrows(expectedException, () -> ConfigurationWatchListUtil.getConfigurationWatchList(mockContext));
        }
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    @Test
    @DisplayName("A Mockito mock of ConfigurationWatchList is returned correctly")
    void getConfigurationWatchList_returnsMockInstance() {
        // given – create a Mockito mock of the concrete class
        ConfigurationWatchList mockInstance = mock(ConfigurationWatchList.class);
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockInstance);
        // when
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // then
        assertSame(mockInstance, result, "The mock instance stored in the Context must be returned unchanged");
        verify(mockContext).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }
}
