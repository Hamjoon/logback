package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NOPModelHandler_makeInstance_Test {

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
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(mockContext, strictIC), org.junit.jupiter.params.provider.Arguments.of(mockContext, nullIC));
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
}
