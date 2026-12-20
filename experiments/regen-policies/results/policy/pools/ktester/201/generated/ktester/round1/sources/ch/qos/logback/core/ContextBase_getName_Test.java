package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// retained for consistency with the template; not used here
@ExtendWith(MockitoExtension.class)
class ContextBase_getName_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh instance.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        context = null;
    }

    /**
     * Supplies diverse name strings for the parameterized test.
     */
    private static Stream<Arguments> provideNamesForSetName() {
        // Empty string
        String empty = "";
        // Unicode characters (Greek letters αβγ)
        String unicode = "Context-123_αβγ";
        // Very long name (200 'x' characters appended)
        String longName = "VeryLongContextName_" + "x".repeat(200);
        return Stream.of(Arguments.of(empty), Arguments.of(unicode), Arguments.of(longName));
    }

    @Test
    void getName_ShouldReturnNull_WhenContextIsNew() {
        assertNull(context.getName(), "A newly created ContextBase should have a null name");
    }

    @Test
    void getName_ShouldReturnValue_AfterSuccessfulSetName() throws IllegalStateException {
        String expectedName = "myContext";
        context.setName(expectedName);
        assertEquals(expectedName, context.getName(), "getName() should return the value previously set via setName()");
    }

    @Test
    void getName_ShouldRemainUnchanged_WhenRenamingIsForbidden() {
        String firstName = "first";
        String secondName = "second";
        // First set succeeds.
        context.setName(firstName);
        assertEquals(firstName, context.getName(), "Initial setName should store the name correctly");
        // Second set should fail and throw IllegalStateException.
        assertThrows(IllegalStateException.class, () -> context.setName(secondName), "Renaming an already‑named context must throw IllegalStateException");
        // Verify that the original name is still present.
        assertEquals(firstName, context.getName(), "After a failed rename attempt the original name must remain unchanged");
    }

    /**
     * Parameterized test covering a range of valid name values, including
     * empty strings, Unicode characters and very long strings.
     */
    @ParameterizedTest(name = "[{index}] setName({0}) → getName() = {0}")
    @MethodSource("provideNamesForSetName")
    void getName_ShouldReturnExactValue_AfterSetName(String nameToSet) {
        // Act
        context.setName(nameToSet);
        // Assert
        assertEquals(nameToSet, context.getName(), "getName() must return exactly the value supplied to setName()");
    }
}