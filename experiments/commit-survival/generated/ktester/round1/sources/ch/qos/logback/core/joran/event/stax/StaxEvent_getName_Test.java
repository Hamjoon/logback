package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StaxEvent_getName_Test {

    /**
     * Mocked {@link Location} – required by the {@link StaxEvent} constructor.
     */
    @Mock
    Location mockLocation;

    /**
     * Instance of the class under test.
     */
    StaxEvent event;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled automatically by MockitoExtension) and create the SUT.
        // Using a deterministic name to make the original simple test clear.
        String testName = "sampleElement";
        event = new StaxEvent(testName, mockLocation);
    }

    /**
     * Provides a stream of test arguments: each argument consists of the
     * name supplied to the {@link StaxEvent} constructor and the expected
     * result from {@link StaxEvent#getName()}.
     *
     * <p>The expected result is identical to the input name, including
     * {@code null}, empty strings, whitespace, control characters,
     * Unicode characters, XML‑like characters and a very long string.</p>
     */
    static Stream<Arguments> nameProvider() {
        // Normal and edge‑case names
        String whitespace = "   ";
        String controlChars = "\t\n";
        String unicode = "名前";
        String xmlLike = "<tag>";
        // 1024‑character string
        String longName = "a".repeat(1024);
        return Stream.of(// ---- Basic behavior ----
        Arguments.of("exampleName", "exampleName"), Arguments.of("", ""), Arguments.of(null, null), // ---- Edge cases ----
        Arguments.of(whitespace, whitespace), Arguments.of(controlChars, controlChars), Arguments.of(unicode, unicode), Arguments.of(xmlLike, xmlLike), Arguments.of(longName, longName));
    }

    @Test
    @DisplayName("getName() should return the name supplied to the constructor")
    void getName_returnsConstructorName() {
        // Given – the SUT has been created in @BeforeEach with name "sampleElement"
        // When
        String actualName = event.getName();
        // Then
        assertEquals("sampleElement", actualName, "The name returned by getName() must match the value passed to the constructor");
    }

    @Test
    @DisplayName("getName() should correctly handle a null name")
    void getName_handlesNullName() {
        // Given
        StaxEvent nullNameEvent = new StaxEvent(null, mockLocation);
        // When
        String actualName = nullNameEvent.getName();
        // Then
        assertNull(actualName, "When the constructor receives a null name, getName() should return null");
    }

    @ParameterizedTest(name = "getName() returns \"{0}\" (expected same value)")
    @MethodSource("nameProvider")
    @DisplayName("Parameterized test for various name inputs")
    void getName_parameterizedTests(String inputName, String expectedName) {
        // Given – construct a StaxEvent with the supplied name
        StaxEvent paramEvent = new StaxEvent(inputName, mockLocation);
        // When
        String actualName = paramEvent.getName();
        // Then – the returned name must be exactly the same as the constructor argument
        assertEquals(expectedName, actualName, () -> "getName() should return the exact name supplied to the constructor");
    }
}
