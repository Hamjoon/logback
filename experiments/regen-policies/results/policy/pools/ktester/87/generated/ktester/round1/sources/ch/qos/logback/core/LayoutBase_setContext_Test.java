package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LayoutBase_setContext_Test {

    private DummyLayout layout;

    /**
     * A minimal concrete implementation of {@link LayoutBase} for testing purposes.
     */
    private static class DummyLayout extends LayoutBase<Object> {

        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public String doLayout(Object event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        layout = new DummyLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference – helps the GC and isolates tests.
        layout = null;
    }

    /**
     * Provides the different {@code setContext} scenarios.
     *
     * <p>Each {@link Arguments} consists of:</p>
     * <ol>
     *   <li>A list of {@link Context} objects that will be passed to {@code setContext}
     *       sequentially.</li>
     *   <li>The expected {@link Context} that should be returned by {@code getContext()}
     *       after all calls.</li>
     *   <li>A human‑readable description used as the test name.</li>
     * </ol>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> setContextScenarios() {
        // Create distinct mock Context instances.
        Context ctxFirst = mock(Context.class);
        Context ctxSecond = mock(Context.class);
        Context ctxSingle = mock(Context.class);
        return Stream.of(// 1️⃣ Single non‑null context.
        org.junit.jupiter.params.provider.Arguments.of(// calls to setContext
        List.of(ctxSingle), // expected result
        ctxSingle, "Single non‑null Context should be stored"), // 2️⃣ Null context clears the stored value.
        org.junit.jupiter.params.provider.Arguments.of(List.of((Context) null), null, "Setting null should result in a null Context"), // 3️⃣ Overwrite: second call replaces the first.
        org.junit.jupiter.params.provider.Arguments.of(List.of(ctxFirst, ctxSecond), ctxSecond, "Subsequent setContext should overwrite previous Context"));
    }

    @Test
    void setContext_assignsContextCorrectly() {
        // GIVEN
        Context mockContext = mock(Context.class);
        // WHEN
        layout.setContext(mockContext);
        // THEN
        assertSame(mockContext, layout.getContext(), "LayoutBase#setContext should store the supplied Context instance");
    }

    /**
     * Executes the {@code setContext} scenarios defined in {@link #setContextScenarios()}.
     *
     * @param contextsToSet the sequence of Context objects to pass to {@code setContext}
     * @param expected      the Context instance expected to be returned by {@code getContext()}
     * @param description   a short description for the test case (used as display name)
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("setContextScenarios")
    void setContext_behaviour(List<Context> contextsToSet, Context expected, String description) {
        // Apply each context in the order defined by the test case.
        for (Context ctx : contextsToSet) {
            layout.setContext(ctx);
        }
        // Verify that getContext returns exactly the expected instance.
        assertSame(expected, layout.getContext(), "LayoutBase#setContext should store the supplied Context instance");
    }
}
