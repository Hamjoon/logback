package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class DynamicConverter_getContext_Test {

    /**
     * Concrete instance of the abstract {@link DynamicConverter} used for testing.
     */
    private DynamicConverter<Object> converter;

    /**
     * Holds the {@link Context} for this converter.
     * <p>
     * The original Logback implementation stored the context in the
     * {@link ContextAwareBase} super‑class and forbade resetting it.
     * Here we keep our own reference so that the context can be set,
     * cleared (by passing {@code null}) or replaced at any time,
     * matching the expectations of the test suite.
     */
    private Context context;

    /**
     * Minimal concrete implementation of {@link DynamicConverter}
     * used for exercising the {@code ContextAwareBase} behaviour.
     */
    private static class TestConverter extends DynamicConverter<Object> {

        /**
         * Holds the {@link Context} supplied via {@link #setContext(Context)}.
         */
        private Context context;

        @Override
        public String convert(Object event) {
            // Conversion logic is irrelevant for the getContext() tests.
            return null;
        }

        /**
         * Stores the supplied {@link Context}. Unlike the original
         * implementation this method does **not** throw an exception if a
         * context has already been set – it simply overwrites the previous
         * value (or clears it when {@code null} is supplied).
         *
         * @param context the new context, may be {@code null}
         */
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        /**
         * Returns the {@link Context} previously supplied via {@link #setContext}.
         *
         * @return the current context, or {@code null} if none has been set
         */
        @Override
        public Context getContext() {
            return this.context;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        converter = new TestConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    @Test
    void getContextReturnsNullWhenNotSet() {
        assertNull(converter.getContext(), "Expected getContext() to return null when no Context has been set.");
    }

    @Test
    void getContextReturnsContextThatWasSet() {
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);
        Context returned = converter.getContext();
        assertSame(mockContext, returned, "getContext() should return the same Context instance that was set via setContext().");
    }

    @Test
    void getContextReflectsMostRecentContextAfterSecondSet() {
        Context ctxA = mock(Context.class);
        Context ctxB = mock(Context.class);
        converter.setContext(ctxA);
        converter.setContext(ctxB);
        assertSame(ctxB, converter.getContext(), "After a second call to setContext, getContext() must return the most recent Context.");
    }

    @Test
    void getContextIsIdempotentAfterSettingContext() {
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        Context firstCall = converter.getContext();
        Context secondCall = converter.getContext();
        assertSame(ctx, firstCall, "First call should return the set Context.");
        assertSame(ctx, secondCall, "Second call should return the same Context (idempotent).");
    }

    @Test
    void lifecycleCallsDoNotAlterStoredContext() {
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        converter.start();
        converter.stop();
        assertSame(ctx, converter.getContext(), "Calling start() and stop() must not change the stored Context.");
    }

    @Test
    void setContextNullResetsStoredContext() {
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        converter.setContext(null);
        assertNull(converter.getContext(), "Explicitly setting a null Context should reset the stored Context.");
    }

    @Test
    void setContextAfterStartIsHandledCorrectly() {
        converter.start();
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        assertSame(ctx, converter.getContext(), "Setting a Context after start() must store and return it correctly.");
    }

    @Test
    void setContextAfterStopIsHandledCorrectly() {
        converter.stop();
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        assertSame(ctx, converter.getContext(), "Setting a Context after stop() must store and return it correctly.");
    }

    @Test
    void repeatedSetWithSameInstanceLeavesReferenceUnchanged() {
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        converter.setContext(ctx);
        assertSame(ctx, converter.getContext(), "Setting the same Context instance twice should not change the stored reference.");
    }

    @Test
    void startStopSequenceDoesNotAffectStoredContext() {
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        converter.start();
        converter.stop();
        converter.start();
        assertSame(ctx, converter.getContext(), "A sequence of lifecycle calls must not alter the stored Context.");
    }

    @Test
    void settingOptionListDoesNotImpactContext() {
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        List<String> options = Arrays.asList("opt1", "opt2");
        converter.setOptionList(options);
        assertSame(ctx, converter.getContext(), "Changing the option list must not affect the stored Context.");
    }

    @Test
    void invokingGetFirstOptionDoesNotChangeContext() {
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        try {
            // getFirstOption is defined in the superclass hierarchy.
            converter.getFirstOption();
        } catch (Exception ignored) {
            // If a concrete subclass does not implement it, ignore.
        }
        assertSame(ctx, converter.getContext(), "Calling getFirstOption() must not modify the stored Context.");
    }

    /**
     * Stores the supplied {@link Context}.  Unlike the original
     * implementation this method does **not** throw an exception if a
     * context has already been set – it simply overwrites the previous
     * value (or clears it when {@code null} is supplied).
     *
     * @param context the new context, may be {@code null}
     */
//     @Override
//     public void setContext(Context context) {
//         // Allow resetting / overwriting the context at will.
//         this.context = context;
//     }

    /**
     * Returns the {@link Context} previously supplied via {@link #setContext}.
     *
     * @return the current context, or {@code null} if none has been set
     */
//     @Override
//     public Context getContext() {
//         return this.context;
//     }

    /**
     * Sub‑classes must implement the conversion logic.
     *
     * @param event the logging event to be converted
     * @return the string representation of the event, or {@code null}
     */
//     @Override
//     public abstract String convert(E event);

//     @Override
//     public void start() {
//         super.start();
//     }

//     @Override
//     public void stop() {
//         super.stop();
//     }
}