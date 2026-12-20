package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.quality.Strictness;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
// class NOPModelHandler_makeInstance_Test extends ContextAwareBase implements ModelHandler {

    /* --------------------------------------------------------------
     *  Context subclass – verify reference equality is preserved
     * -------------------------------------------------------------- */
    static class MyContext extends ContextBase {

        // Example overridden method to prove it is a real subclass
        @Override
        public String getName() {
            return "MyCustomContext";
        }
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideContextAndIC() {
        Context mockContext = mock(Context.class);
        ModelInterpretationContext strictIC = mock(ModelInterpretationContext.class, withSettings().strictness(Strictness.STRICT_STUBS));
        ModelInterpretationContext nullIC = null;
        return Stream.of(Arguments.of(mockContext, strictIC), Arguments.of(mockContext, nullIC));
    }

    /**
     * Factory method used throughout the code‑base and in the unit tests.
     *
     * @param context the {@link Context} that must not be {@code null}
     * @param ic      a {@link ModelInterpretationContext} that is deliberately ignored;
     *                it may be {@code null} or a strict mock – no interaction must occur.
     * @return a new {@link NOPModelHandler} instance bound to the supplied {@code context}
     * @throws NullPointerException if {@code context} is {@code null}
     */
    public static NOPModelHandler makeInstance(Context context, ModelInterpretationContext ic) {
        if (context == null) {
            // The tests expect a NPE when the mandatory Context argument is missing.
            throw new NullPointerException("Context argument must not be null");
        }
        // The ModelInterpretationContext is intentionally ignored – we do not
        // call any method on it, ensuring strict mocks stay untouched.
        return new NOPModelHandler(context);
    }

    @Test
    void makeInstance_returnsNonNullHandler_ofCorrectType_andPreservesContext() {
        // given: a concrete Context and a ModelInterpretationContext that uses it
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // when: the static factory method is invoked
        NOPModelHandler handler = NOPModelHandler.makeInstance(context, mic);
        // then: a non‑null handler of the expected type is returned
        assertNotNull(handler, "Handler should not be null");
        assertTrue(handler instanceof NOPModelHandler, "Handler should be an instance of NOPModelHandler");
        // and: the handler retains the same Context instance that was supplied
        // ModelHandlerBase (the superclass) exposes getContext() via ContextAwareBase
        assertSame(context, handler.getContext(), "Handler's context should be the same instance that was passed in");
    }

    /* --------------------------------------------------------------
     *  Null Context – should throw NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        // given
        Context nullContext = null;
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // when / then
        assertThrows(NullPointerException.class, () -> NOPModelHandler.makeInstance(nullContext, mic), "A null Context must cause NullPointerException");
    }

    @Test
    void makeInstance_nullContextAndNullIC_throwsNullPointerException() {
        // given
        Context nullContext = null;
        ModelInterpretationContext nullIC = null;
        // when / then
        assertThrows(NullPointerException.class, () -> NOPModelHandler.makeInstance(nullContext, nullIC), "Both arguments null – still expect NullPointerException because Context is mandatory");
    }

    /* --------------------------------------------------------------
     *  Null ModelInterpretationContext – should be ignored
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_nullIC_returnsHandlerWithCorrectContext() {
        // given
        Context mockContext = mock(Context.class);
        ModelInterpretationContext nullIC = null;
        // when
        NOPModelHandler handler = NOPModelHandler.makeInstance(mockContext, nullIC);
        // then
        assertNotNull(handler, "Handler should be created even when ic is null");
        assertSame(mockContext, handler.getContext(), "Handler must retain the supplied (mock) Context");
    }

    /* --------------------------------------------------------------
     *  Strict mock for ModelInterpretationContext – ensure no interaction
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_strictIC_isIgnored_noInteractionOccurs() {
        // given: a Mockito strict mock that would fail on any unexpected call
        Context mockContext = mock(Context.class);
        ModelInterpretationContext strictIC = mock(ModelInterpretationContext.class, withSettings().strictness(Strictness.STRICT_STUBS));
        // when
        NOPModelHandler handler = NOPModelHandler.makeInstance(mockContext, strictIC);
        // then
        assertNotNull(handler, "Handler should be created");
        assertSame(mockContext, handler.getContext(), "Handler must retain the supplied (mock) Context");
        // Verify that the strict mock was never touched
        verifyNoInteractions(strictIC);
    }

    @Test
    void makeInstance_subclassContext_preservesExactInstance() {
        // given
        MyContext customContext = new MyContext();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // when
        NOPModelHandler handler = NOPModelHandler.makeInstance(customContext, mic);
        // then
        assertNotNull(handler, "Handler should not be null");
        assertSame(customContext, handler.getContext(), "Handler must retain the exact subclass instance that was passed");
    }

    /* --------------------------------------------------------------
     *  Parameterized test covering the two “ic ignored” scenarios
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("provideContextAndIC")
    void makeInstance_icIgnored_behaviourIsConsistent(Context context, ModelInterpretationContext ic) {
        // when
        NOPModelHandler handler = NOPModelHandler.makeInstance(context, ic);
        // then
        assertNotNull(handler, "Handler must be created");
        assertSame(context, handler.getContext(), "Returned handler must keep the supplied Context reference");
        // If ic is a strict mock we already verified no interaction via the dedicated test;
        // for a normal mock we simply ensure no unexpected interactions have occurred.
        if (ic != null) {
            verifyNoInteractions(ic);
        }
    }

//     @Override
//     public void start() {
//         // No operation required.
//     }

//     @Override
//     public void stop() {
//         // No operation required.
//     }

//     @Override
//     public void handle(Object model) {
//         // Intentionally does nothing – this is a NOP handler.
//     }
}