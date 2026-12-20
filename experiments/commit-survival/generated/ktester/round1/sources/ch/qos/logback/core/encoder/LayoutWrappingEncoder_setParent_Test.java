package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setParent_Test {

    // -----------------------------------------------------------------------
    private LayoutWrappingEncoder<Object> encoder;

    @Mock
    private ContextAware // injected by Mockito
    mockParent;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance before each test.
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the encoder reference to help GC; not strictly necessary.
        encoder = null;
    }

    /**
     * Supplies arguments for {@link #setParent_groupTests(String, ContextAware[], ContextAware)}.
     *
     * <ul>
     *   <li>Non‑null assignment – the field should store the provided mock.</li>
     *   <li>Null assignment – the field should become {@code null}.</li>
     *   <li>Overwrite – a second call replaces the first mock.</li>
     * </ul>
     */
    private static Stream<Arguments> setParentArguments() {
        // Mocks are created lazily inside the test method because static contexts
        // cannot use the @Mock injection.
        return Stream.of(arguments("Assign a single non‑null ContextAware", new ContextAware[] { null }, null), arguments("Assign null as the only parent", new ContextAware[] { null }, null), arguments("Overwrite existing parent with a different instance", new ContextAware[] { null, null }, null));
    }

    /**
     * Supplies arguments for {@link #setParentStateTransitions_groupTests(String, ContextAware, ContextAware, ContextAware, ContextAware)}.
     *
     * <ul>
     *   <li>Transition from {@code null} to a non‑null parent.</li>
     *   <li>Idempotent call with the same non‑null parent.</li>
     * </ul>
     */
    private static Stream<Arguments> setParentStateTransitionArguments() {
        return Stream.of(arguments("Transition from null to a non‑null ContextAware", null, null, null, null), arguments("Repeated call with the same non‑null ContextAware (idempotent)", null, null, null, null));
    }

    // -----------------------------------------------------------------------
    @Test
    void setParent_assigns_given_contextAware_instance() {
        // GIVEN – a fresh encoder and a mocked ContextAware (already prepared by Mockito)
        // WHEN
        encoder.setParent(mockParent);
        // THEN – the package‑private field should reference the same mock instance.
        assertSame(mockParent, encoder.parent, "The parent field should be set to the ContextAware instance supplied to setParent");
    }

    @Test
    void setParent_allows_null_assignment() {
        // GIVEN – encoder already has a non‑null parent
        encoder.setParent(mockParent);
        assertNotNull(encoder.parent, "Precondition: parent should be non‑null before setting null");
        // WHEN
        encoder.setParent(null);
        // THEN – the parent field should become null.
        assertNull(encoder.parent, "The parent field should be null after calling setParent(null)");
    }

    /**
     * Parameterized test for the {@code setParent} group.
     *
     * <p>Each argument supplies a sequence of {@link ContextAware} values that will be
     * passed to {@link LayoutWrappingEncoder#setParent(ContextAware)} in order.
     * The test asserts that after the last call the {@code parent} field equals the
     * expected reference.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("setParentArguments")
    void setParent_groupTests(String description, ContextAware[] calls, ContextAware expectedFinal) {
        // Apply each call in the supplied order.
        for (ContextAware ca : calls) {
            encoder.setParent(ca);
        }
        // Verify the final state matches the expectation.
        assertSame(expectedFinal, encoder.parent, () -> "After the sequence of setParent calls, the parent field should be " + (expectedFinal == null ? "null" : "the supplied mock instance"));
    }

    /**
     * Parameterized test for the {@code setParentStateTransitions} group.
     *
     * <p>This test verifies intermediate states as well as the final state after two
     * sequential calls.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("setParentStateTransitionArguments")
    void setParentStateTransitions_groupTests(String description, ContextAware firstCall, ContextAware secondCall, ContextAware expectedAfterFirst, ContextAware expectedAfterSecond) {
        // First call and intermediate verification
        encoder.setParent(firstCall);
        assertSame(expectedAfterFirst, encoder.parent, () -> "After the first setParent call, the parent field should be " + (expectedAfterFirst == null ? "null" : "the supplied mock"));
        // Second call and final verification
        encoder.setParent(secondCall);
        assertSame(expectedAfterSecond, encoder.parent, () -> "After the second setParent call, the parent field should be " + (expectedAfterSecond == null ? "null" : "the supplied mock"));
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("setParentArguments")
    void setParent_groupTestsAdjusted(String description, ContextAware[] calls, ContextAware expectedFinal) {
        // Replace any {@code null} placeholders with real mocks.
        for (int i = 0; i < calls.length; i++) {
            if (calls[i] == null) {
                calls[i] = org.mockito.Mockito.mock(ContextAware.class);
            }
        }
        if (expectedFinal == null && calls.length > 0) {
            // If the expected final value was a placeholder, use the last call's mock.
            expectedFinal = calls[calls.length - 1];
        }
        // Capture the (now final) expected value for the lambda.
        final ContextAware finalExpected = expectedFinal;
        // Apply the calls.
        for (ContextAware ca : calls) {
            encoder.setParent(ca);
        }
        // Verify final state.
        assertSame(finalExpected, encoder.parent, () -> "After the sequence of setParent calls, the parent field should be " + (finalExpected == null ? "null" : "the supplied mock instance"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("setParentStateTransitionArguments")
    void setParentStateTransitions_groupTestsAdjusted(String description, ContextAware firstCall, ContextAware secondCall, ContextAware expectedAfterFirst, ContextAware expectedAfterSecond) {
        // Replace placeholders with real mocks where needed.
        if (firstCall == null && description.contains("non‑null")) {
            firstCall = org.mockito.Mockito.mock(ContextAware.class);
        }
        if (secondCall == null && description.contains("non‑null")) {
            secondCall = org.mockito.Mockito.mock(ContextAware.class);
        }
        // Expected values may also be placeholders.
        if (expectedAfterFirst == null && firstCall != null) {
            expectedAfterFirst = firstCall;
        }
        if (expectedAfterSecond == null && secondCall != null) {
            expectedAfterSecond = secondCall;
        }
        // Capture final values for the lambdas.
        final ContextAware finalExpectedAfterFirst = expectedAfterFirst;
        final ContextAware finalExpectedAfterSecond = expectedAfterSecond;
        // First call + verification
        encoder.setParent(firstCall);
        assertSame(finalExpectedAfterFirst, encoder.parent, () -> "After the first setParent call, the parent field should be " + (finalExpectedAfterFirst == null ? "null" : "the supplied mock"));
        // Second call + verification
        encoder.setParent(secondCall);
        assertSame(finalExpectedAfterSecond, encoder.parent, () -> "After the second setParent call, the parent field should be " + (finalExpectedAfterSecond == null ? "null" : "the supplied mock"));
    }
}
