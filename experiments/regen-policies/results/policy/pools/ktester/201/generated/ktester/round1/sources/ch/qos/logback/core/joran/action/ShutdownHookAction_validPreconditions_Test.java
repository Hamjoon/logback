package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ShutdownHookAction_validPreconditions_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    private SaxEventInterpretationContext interpretationContext;

    private ShutdownHookAction action;

    @BeforeEach
    void setupBeforeEach() {
        // Build a real interpretation context using the mocked collaborators.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // The class under test has a public no‑arg constructor.
        action = new ShutdownHookAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the fields to help GC and avoid accidental reuse.
        interpretationContext = null;
        action = null;
    }

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * @return a stream of arguments for the parameterized test.
     */
    static Stream<Arguments> validPreconditionsProvider() {
        // The test class uses Mockito to provide a mock {@link Attributes} instance.
        // For readability we create a fresh mock within the provider using Mockito's
        // inline mock creation (the same mock can be reused because the method under test
        // does not interact with it).
        Attributes mockAttrs = org.mockito.Mockito.mock(Attributes.class);
        // Helper to create a non‑null interpretation context using dummy mocks.
        SaxEventInterpretationContext nonNullContext = new SaxEventInterpretationContext(org.mockito.Mockito.mock(Context.class), org.mockito.Mockito.mock(SaxEventInterpreter.class));
        return Stream.of(// 1. Standard case: all arguments are non‑null.
        Arguments.of(nonNullContext, "shutdownHook", mockAttrs, true, "Standard case: all arguments are non‑null; method should simply return true."), // 2. Interpretation context is null.
        Arguments.of(null, "shutdownHook", mockAttrs, true, "Interpretation context is null; method does not inspect the argument and must still return true."), // 3. Element name is null.
        Arguments.of(nonNullContext, null, mockAttrs, true, "Element name is null; method should ignore it and return true."), // 4. Empty string for name.
        Arguments.of(nonNullContext, "", mockAttrs, true, "Empty string for name; still no validation logic, so true is returned."), // 5. Attributes argument is null.
        Arguments.of(nonNullContext, "shutdownHook", null, true, "Attributes argument is null; method does not use it, so true must be returned."), // 6. All parameters are null.
        Arguments.of(null, null, null, true, "All parameters are null; method is defensive‑free and should still return true without throwing."));
    }

    @Test
    void validPreconditionsReturnsTrueWithNormalParameters() {
        boolean result = action.validPreconditions(interpretationContext, "shutdownHook", mockAttributes);
        assertTrue(result, "validPreconditions should return true for normal inputs");
    }

    @Test
    void validPreconditionsReturnsTrueWhenNameIsNull() {
        boolean result = action.validPreconditions(interpretationContext, null, mockAttributes);
        assertTrue(result, "validPreconditions should return true even when the element name is null");
    }

    @Test
    void validPreconditionsReturnsTrueWhenAttributesAreNull() {
        boolean result = action.validPreconditions(interpretationContext, "shutdownHook", null);
        assertTrue(result, "validPreconditions should return true even when attributes are null");
    }

    @Test
    void validPreconditionsReturnsTrueWhenBothNameAndAttributesAreNull() {
        boolean result = action.validPreconditions(interpretationContext, null, null);
        assertTrue(result, "validPreconditions should return true when both name and attributes are null");
    }

    /**
     * Parameterized test that iterates over all cases described in the JSON test data.
     * Each case supplies a combination of arguments and the expected boolean result.
     *
     * Because {@code validPreconditions} is deliberately permissive, every case expects {@code true}.
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("validPreconditionsProvider")
    void validPreconditionsParameterizedTest(SaxEventInterpretationContext ctx, String name, Attributes attrs, boolean expected, String description) {
        // Act
        boolean result = action.validPreconditions(ctx, name, attrs);
        // Assert
        assertTrue(result, () -> "validPreconditions should return true for case: " + description);
    }
}
