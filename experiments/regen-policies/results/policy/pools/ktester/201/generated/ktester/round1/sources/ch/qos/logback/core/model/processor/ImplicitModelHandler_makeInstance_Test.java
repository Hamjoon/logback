package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@ExtendWith(MockitoExtension.class)
// enables non‑static @MethodSource methods
@TestInstance(Lifecycle.PER_CLASS)
class ImplicitModelHandler_makeInstance_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    BeanDescriptionCache mockBeanCache;

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final Context context;

        final ModelInterpretationContext mic;

        final boolean micReturnsCache;

        final Class<? extends Throwable> expectedException;

        ArgumentsHolder(Context context, ModelInterpretationContext mic, boolean micReturnsCache, Class<? extends Throwable> expectedException) {
            this.context = context;
            this.mic = mic;
            this.micReturnsCache = micReturnsCache;
            this.expectedException = expectedException;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mic mock to return the bean cache mock when requested.
        // Use lenient stubbing because some tests pass a null mic and therefore never invoke this stub.
        lenient().when(mockMic.getBeanDescriptionCache()).thenReturn(mockBeanCache);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify no unexpected interactions with mocks
        verifyNoMoreInteractions(mockContext, mockMic, mockBeanCache);
    }

    /* --------------------------------------------------------------
     *  Helper to read private fields via reflection.
     * -------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException e) {
            // The field might be declared in a superclass (ModelHandlerBase)
            try {
                Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception ex) {
                fail("Unable to access field '" + fieldName + "': " + ex);
                // unreachable
                return null;
            }
        } catch (IllegalAccessException e) {
            fail("Unable to read field '" + fieldName + "': " + e);
            // unreachable
            return null;
        }
    }

    /* --------------------------------------------------------------
     *  Parameterized test covering combinations of null / non‑null arguments
     * -------------------------------------------------------------- */
    Stream<ArgumentsHolder> argumentProvider() {
        // context, mic, micReturnsCache, expectedException (null = no exception)
        return Stream.of(// null context – should *not* throw (the implementation allows null)
        new ArgumentsHolder(null, mockMic, true, null), new ArgumentsHolder(mockContext, mockMic, true, null), new ArgumentsHolder(mockContext, mockMic, false, null), // null mic – must throw NPE
        new ArgumentsHolder(mockContext, null, true, NullPointerException.class));
    }

    @Test
    void makeInstance_returnsNonNullImplicitModelHandler() {
        // when
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);
        // then
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof ImplicitModelHandler, "Returned object should be an instance of ImplicitModelHandler");
        // Verify that the mic was asked for its BeanDescriptionCache exactly once
        verify(mockMic, times(1)).getBeanDescriptionCache();
    }

    @Test
    void makeInstance_propagatesContextAndBeanCacheToConstructor() {
        // when
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);
        // then
        assertNotNull(handler, "Handler must be created");
        // ModelHandlerBase (the superclass) exposes getContext()
        assertSame(mockContext, handler.getContext(), "Handler should retain the same Context instance supplied to makeInstance");
        verify(mockMic, times(1)).getBeanDescriptionCache();
    }

    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        // given
        Context nullContext = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ImplicitModelHandler.makeInstance(nullContext, mockMic), "Passing a null Context should result in NullPointerException");
    }

    @Test
    void makeInstance_withNullMic_throwsNullPointerException() {
        // given
        ModelInterpretationContext nullMic = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ImplicitModelHandler.makeInstance(mockContext, nullMic), "Passing a null ModelInterpretationContext should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Normal behaviour – non‑null bean cache
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_returnsNonNullHandler_withNonNullCache() {
        // when
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);
        // then
        assertNotNull(handler, "Factory must return a non‑null handler");
        assertSame(mockContext, handler.getContext(), "Handler should retain the supplied Context instance");
        // Verify that the bean cache stored inside the handler equals the mock cache
        BeanDescriptionCache actualCache = (BeanDescriptionCache) getPrivateField(handler, "beanDescriptionCache");
        assertSame(mockBeanCache, actualCache, "Handler should store the BeanDescriptionCache obtained from the mic");
        verify(mockMic, times(1)).getBeanDescriptionCache();
    }

    /* --------------------------------------------------------------
     *  Normal behaviour – mic returns null bean cache
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_returnsHandler_whenMicProvidesNullCache() {
        // given
        when(mockMic.getBeanDescriptionCache()).thenReturn(null);
        // when
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);
        // then
        assertNotNull(handler, "Handler must still be created even if bean cache is null");
        assertSame(mockContext, handler.getContext(), "Context should be stored unchanged");
        BeanDescriptionCache actualCache = (BeanDescriptionCache) getPrivateField(handler, "beanDescriptionCache");
        assertNull(actualCache, "BeanDescriptionCache field should be null when mic returns null");
        verify(mockMic, times(1)).getBeanDescriptionCache();
    }

    /* --------------------------------------------------------------
     *  Null Context handling – should still create a handler
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_allowsNullContext() {
        // when
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(null, mockMic);
        // then
        assertNotNull(handler, "Handler must be created even when Context is null");
        assertNull(handler.getContext(), "Stored Context should be null");
        BeanDescriptionCache actualCache = (BeanDescriptionCache) getPrivateField(handler, "beanDescriptionCache");
        assertSame(mockBeanCache, actualCache, "Bean cache should still be the one obtained from mic");
        verify(mockMic, times(1)).getBeanDescriptionCache();
    }

    /* --------------------------------------------------------------
     *  Null Mic handling – should throw NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_nullMic_throwsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> ImplicitModelHandler.makeInstance(mockContext, null), "Passing a null ModelInterpretationContext must result in NPE");
    }

    /* --------------------------------------------------------------
     *  Mic throws a runtime exception – should propagate unchanged
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_micThrowsException_propagatesIt() {
        // given
        IllegalStateException failure = new IllegalStateException("cache failure");
        when(mockMic.getBeanDescriptionCache()).thenThrow(failure);
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> ImplicitModelHandler.makeInstance(mockContext, mockMic), "Exception from mic should propagate");
        assertSame(failure, thrown, "The same exception instance should be re‑thrown");
    }

    @ParameterizedTest
    @MethodSource("argumentProvider")
    void makeInstance_parameterized(ArgumentsHolder holder) {
        // Arrange
        if (holder.mic != null) {
            when(holder.mic.getBeanDescriptionCache()).thenReturn(holder.micReturnsCache ? mockBeanCache : null);
        }
        // Act & Assert
        if (holder.expectedException != null) {
            assertThrows(holder.expectedException, () -> ImplicitModelHandler.makeInstance(holder.context, holder.mic));
        } else {
            ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(holder.context, holder.mic);
            assertNotNull(handler, "Handler should be created");
            assertSame(holder.context, handler.getContext(), "Stored context must match the supplied one");
            BeanDescriptionCache actualCache = (BeanDescriptionCache) getPrivateField(handler, "beanDescriptionCache");
            if (holder.micReturnsCache) {
                assertSame(mockBeanCache, actualCache);
            } else {
                assertNull(actualCache);
            }
        }
    }

    @Test
    void makeInstance_withNullContext_allowsNullContext() {
        // given
        Context nullContext = null;
        // when / then – no exception should be thrown and a handler is returned
        ImplicitModelHandler handler = assertDoesNotThrow(() -> ImplicitModelHandler.makeInstance(nullContext, mockMic), "Passing a null Context should be allowed");
        assertNotNull(handler, "Handler must still be created");
        assertNull(handler.getContext(), "Stored Context should be null");
    }
}
