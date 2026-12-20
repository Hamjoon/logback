package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_addMissingAttributeError_Test {

    @Mock
    ContextAware mockOrigin;

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpretationContext mockSeic;

    @Mock
    Attributes mockAttributes;

    PreconditionValidator validator;

    @BeforeEach
    void setupBeforeEach() {
        // ContextAwareBase (superclass) expects a non‑null Context.
        when(mockOrigin.getContext()).thenReturn(mockContext);
        // Create a real instance – we will spy it to stub getLocationSuffix()
        validator = new PreconditionValidator(mockOrigin, mockSeic, "testTag", mockAttributes);
        validator = spy(validator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockOrigin, mockContext, mockSeic, mockAttributes);
    }

    /**
     * Supplies the test data for {@link #addMissingAttributeError_buildsCorrectMessage(String, String)}.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the attribute name to pass (may be {@code null})</li>
     *   <li>a short description used only for the test's display name</li>
     * </ul>
     */
    private static Stream<Arguments> missingAttributeCases() {
        return Stream.of(// Typical non‑empty attribute name
        Arguments.of("file", "Typical non‑empty name"), // Empty string
        Arguments.of("", "Empty string"), // Null value – Java concatenation yields the literal \"null\"
        Arguments.of(null, "Null attribute name"), // Special XML characters – must be preserved verbatim
        Arguments.of("a<b>&\"", "Special XML characters"), // Path‑like characters – slashes must be handled correctly
        Arguments.of("path/to/resource", "Path‑like characters"), // Whitespace‑only string – whitespace must be preserved
        Arguments.of("   ", "Whitespace‑only string"), // Unicode characters – ensure proper handling of non‑ASCII text
        Arguments.of("属性", "Unicode characters"));
    }

    @Test
    void addMissingAttributeErrorAddsErrorWithCorrectMessage() {
        // GIVEN
        String attributeName = "myAttribute";
        String locationSuffix = " [line=10, col=5]";
        // Stub the location suffix that the method concatenates
        doReturn(locationSuffix).when(validator).getLocationSuffix();
        // WHEN
        validator.addMissingAttributeError(attributeName);
        // THEN
        String expectedMessage = "Missing attribute [" + attributeName + "]. " + locationSuffix;
        // Verify that addError (inherited from ContextAwareBase) was called with the expected string
        verify(validator).addError(expectedMessage);
    }

    /**
     * Parameterized test that covers a variety of attribute‑name inputs, including
     * typical strings, empty strings, {@code null}, special XML characters,
     * whitespace‑only strings, path‑like strings and Unicode characters.
     *
     * For each case we stub {@code getLocationSuffix()} to return a constant
     * placeholder (\" <location-suffix>\") and verify that {@code addError(...)} is
     * invoked with the correctly formatted message.
     */
    @ParameterizedTest(name = "[{index}] attributeName=''{0}'' – {1}")
    @MethodSource("missingAttributeCases")
    void addMissingAttributeError_buildsCorrectMessage(String attributeName, String description) {
        // GIVEN – a deterministic location suffix
        String locationSuffix = " <location-suffix>";
        doReturn(locationSuffix).when(validator).getLocationSuffix();
        // WHEN – the method under test is invoked
        validator.addMissingAttributeError(attributeName);
        // THEN – the constructed message must match the expected format
        String nameForMessage = (attributeName == null) ? "null" : attributeName;
        String expectedMessage = "Missing attribute [" + nameForMessage + "]. " + locationSuffix;
        verify(validator, times(1)).addError(expectedMessage);
    }
}