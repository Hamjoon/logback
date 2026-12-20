import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ElementPath;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getContext_Test {

    private Context context;

    /**
     * Simple mutable {@link ContextBase} implementation used in a few tests.
     */
    class MutableContext extends ContextBase {

        private String name = "initial";

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh ContextBase for each test to avoid cross‑test interference
        context = new ContextBase();
    }

    @Test
    void getContext_returnsContextProvidedInConstructor() {
        // Given
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // When
        Context returned = recorder.getContext();
        // Then
        assertSame(context, returned, "The context returned should be the one supplied to the constructor");
    }

    @Test
    void getContext_returnsContextWhenUsingElementPathConstructor() {
        // Given
        // default empty path
        ElementPath elementPath = new ElementPath();
        SaxEventRecorder recorder = new SaxEventRecorder(context, elementPath);
        // When
        Context returned = recorder.getContext();
        // Then
        assertSame(context, returned, "The context returned should match the one supplied to the two‑arg constructor");
    }

    @Test
    void setContext_updatesContextReturnedByGetContext() {
        // Given
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        Context newContext = new ContextBase();
        // When
        recorder.setContext(newContext);
        // Then
        assertSame(newContext, recorder.getContext(), "After calling setContext, getContext should return the newly set context");
    }

    @Test
    void testGetContextWhenContextIsSet() {
        // Given: a recorder without a context supplied via constructor
        // use a constructor that accepts a null Context
        SaxEventRecorder recorder = new SaxEventRecorder((Context) null);
        Context mockContext = Mockito.mock(Context.class);
        // When
        recorder.setContext(mockContext);
        // Then
        assertSame(mockContext, recorder.getContext(), "getContext should return the exact instance that was set via setContext");
    }

    @Test
    void testGetContextWhenContextIsNeverSet() {
        // Given: a recorder instantiated with a null Context and never set a context
        SaxEventRecorder recorder = new SaxEventRecorder((Context) null);
        // When / Then
        assertNull(recorder.getContext(), "If no context has been set, getContext should return null");
    }

    @Test
    void testGetContextAfterResetToNull() {
        // Given
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // When: clear the context
        recorder.setContext(null);
        // Then
        assertNull(recorder.getContext(), "After calling setContext(null), getContext should return null");
    }

    @Test
    void testGetContextReturnsReferenceNotCopy() {
        // Given: a mutable stub Context implementation
        MutableContext mutableContext = new MutableContext();
        SaxEventRecorder recorder = new SaxEventRecorder((Context) null);
        recorder.setContext(mutableContext);
        // When: obtain the reference and mutate it
        Context returned = recorder.getContext();
        assertTrue(returned instanceof MutableContext, "Returned context should be of our mutable type");
        ((MutableContext) returned).setName("changed");
        // Then: the change must be visible via a second call to getContext()
        Context secondCall = recorder.getContext();
        assertSame(mutableContext, secondCall, "The same instance should be returned on subsequent calls");
        assertEquals("changed", ((MutableContext) secondCall).getName(), "Modifications through the returned reference must affect the stored context");
    }

    @Test
    void testGetContextWhenContextAwareImplIsNull() throws Exception {
        // Given: a recorder with a normally initialised ContextAwareImpl
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // Force the private final field 'contextAwareImpl' to null via reflection
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, null);
        // When / Then: invoking getContext() should throw NullPointerException
        assertThrows(NullPointerException.class, recorder::getContext, "Calling getContext when contextAwareImpl is null must throw NPE");
    }

    @Test
    void testGetContextWhenContextAwareImplThrowsRuntimeException() throws Exception {
        // Given: a mock ContextAwareImpl whose getContext() throws IllegalStateException
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Mockito.when(mockImpl.getContext()).thenThrow(new IllegalStateException("forced exception"));
        // use a constructor that accepts a null Context
        SaxEventRecorder recorder = new SaxEventRecorder((Context) null);
        // Inject the mock into the private final field
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockImpl);
        // When / Then: the IllegalStateException must propagate unchanged
        IllegalStateException thrown = assertThrows(IllegalStateException.class, recorder::getContext, "The IllegalStateException from ContextAwareImpl#getContext should propagate");
        assertEquals("forced exception", thrown.getMessage(), "Exception message should be preserved");
    }
}
