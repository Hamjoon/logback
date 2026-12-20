package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_getContext_Test {

    /**
     * Concrete instance of the abstract {@link DynamicConverter} used for testing.
     */
    private DynamicConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Provide a minimal concrete implementation of the abstract class.
        converter = new DynamicConverter<>() {

            @Override
            public String convert(Object event) {
                // The conversion logic is irrelevant for the getContext() test.
                return null;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        converter = null;
    }

    @Test
    void getContextReturnsNullWhenNotSet() {
        // By default the ContextAwareBase holds no Context.
        assertNull(converter.getContext(), "Expected getContext() to return null when no Context has been set.");
    }

    @Test
    void getContextReturnsContextThatWasSet() {
        // Arrange
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);
        // Act
        Context returned = converter.getContext();
        // Assert
        assertSame(mockContext, returned, "getContext() should return the same Context instance that was set via setContext().");
    }

    @Test
    void getContextReflectsMostRecentContextAfterSecondSet() {
        // Arrange
        Context ctxA = mock(Context.class);
        Context ctxB = mock(Context.class);
        converter.setContext(ctxA);
        // Act – set a second context
        converter.setContext(ctxB);
        // Assert
        assertSame(ctxB, converter.getContext(), "After a second call to setContext, getContext() must return the most recent Context.");
    }

    @Test
    void getContextIsIdempotentAfterSettingContext() {
        // Arrange
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        // Act – call getContext multiple times
        Context firstCall = converter.getContext();
        Context secondCall = converter.getContext();
        // Assert
        assertSame(ctx, firstCall, "First call should return the set Context.");
        assertSame(ctx, secondCall, "Second call should return the same Context (idempotent).");
    }

    @Test
    void lifecycleCallsDoNotAlterStoredContext() {
        // Arrange
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        // Act – invoke lifecycle methods
        converter.start();
        converter.stop();
        // Assert
        assertSame(ctx, converter.getContext(), "Calling start() and stop() must not change the stored Context.");
    }

    @Test
    void setContextNullResetsStoredContext() {
        // Arrange – set a non‑null context first
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        // Act – reset with null
        converter.setContext(null);
        // Assert
        assertNull(converter.getContext(), "Explicitly setting a null Context should reset the stored Context.");
    }

    @Test
    void setContextAfterStartIsHandledCorrectly() {
        // Arrange – start before setting the context
        converter.start();
        Context ctx = mock(Context.class);
        // Act
        converter.setContext(ctx);
        // Assert
        assertSame(ctx, converter.getContext(), "Setting a Context after start() must store and return it correctly.");
    }

    @Test
    void setContextAfterStopIsHandledCorrectly() {
        // Arrange – stop before setting the context
        converter.stop();
        Context ctx = mock(Context.class);
        // Act
        converter.setContext(ctx);
        // Assert
        assertSame(ctx, converter.getContext(), "Setting a Context after stop() must store and return it correctly.");
    }

    @Test
    void repeatedSetWithSameInstanceLeavesReferenceUnchanged() {
        // Arrange
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        // Act – set the same instance again
        converter.setContext(ctx);
        // Assert
        assertSame(ctx, converter.getContext(), "Setting the same Context instance twice should not change the stored reference.");
    }

    @Test
    void startStopSequenceDoesNotAffectStoredContext() {
        // Arrange
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        // Act – perform a start → stop → start sequence
        converter.start();
        converter.stop();
        converter.start();
        // Assert
        assertSame(ctx, converter.getContext(), "A sequence of lifecycle calls must not alter the stored Context.");
    }

    @Test
    void settingOptionListDoesNotImpactContext() {
        // Arrange
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        // Act – modify unrelated state
        List<String> options = Arrays.asList("opt1", "opt2");
        converter.setOptionList(options);
        // Assert
        assertSame(ctx, converter.getContext(), "Changing the option list must not affect the stored Context.");
    }

    @Test
    void invokingGetFirstOptionDoesNotChangeContext() {
        // Arrange
        Context ctx = mock(Context.class);
        converter.setContext(ctx);
        // Act – call an unrelated method from the superclass hierarchy
        // (the actual return value is irrelevant for this test)
        try {
            converter.getFirstOption();
        } catch (Exception ignored) {
            // If the concrete subclass does not implement it, ignore.
        }
        // Assert
        assertSame(ctx, converter.getContext(), "Calling getFirstOption() must not modify the stored Context.");
    }
}
