package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.function.Consumer;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FormatInfo_isLeftPad_Test {

    /**
     * Instance created with the no‑arg constructor (default leftPad = true).
     */
    private FormatInfo defaultInfo;

    /**
     * Instance created with the three‑argument constructor where leftPad is false.
     */
    private FormatInfo leftPadFalseInfo;

    /**
     * Helper class to transport arguments to the parameterised test.
     */
    private static class ArgumentsHolder {

        final String description;

        final Consumer<FormatInfo> mutation;

        final boolean expected;

        ArgumentsHolder(String description, Consumer<FormatInfo> mutation, boolean expected) {
            this.description = description;
            this.mutation = mutation;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default instance – leftPad should be true.
        defaultInfo = new FormatInfo();
        // Explicitly set leftPad to false via the full‑argument constructor.
        // The full‑argument constructor signature is (int min, int max,
        // boolean leftPad, boolean leftTruncate). The values of min/max are irrelevant
        // for the left‑pad flag.
        leftPadFalseInfo = new FormatInfo(0, 0, false, false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector (optional).
        defaultInfo = null;
        leftPadFalseInfo = null;
    }

    /**
     * Supplies the three scenarios described in the JSON test cases:
     * <ul>
     *   <li>default instance → true</li>
     *   <li>setLeftPad(false) → false</li>
     *   <li>setLeftPad(true) after a false → true</li>
     * </ul>
     */
    private static Stream<ArgumentsHolder> leftPadScenarios() {
        return Stream.of(new ArgumentsHolder("Default instance should have leftPad = true", info -> {
            /* no mutation */
        }, true), new ArgumentsHolder("After setLeftPad(false) leftPad must be false", info -> info.setLeftPad(false), false), new ArgumentsHolder("After setLeftPad(true) following a false, leftPad must be true", info -> {
            info.setLeftPad(false);
            info.setLeftPad(true);
        }, true));
    }

    @Test
    @DisplayName("isLeftPad() returns true for a newly created FormatInfo (no‑arg ctor)")
    void isLeftPad_DefaultConstructor_ReturnsTrue() {
        assertTrue(defaultInfo.isLeftPad(), "The default constructor should initialise leftPad to true.");
    }

    @Test
    @DisplayName("isLeftPad() returns true for a FormatInfo created with (min, max) ctor")
    void isLeftPad_MinMaxConstructor_ReturnsTrue() {
        FormatInfo info = new FormatInfo(5, 10);
        assertTrue(info.isLeftPad(), "The (min, max) constructor does not change the default leftPad value; it should be true.");
    }

    @Test
    @DisplayName("isLeftPad() returns false when leftPad is set to false via full‑argument constructor")
    void isLeftPad_FullConstructorWithFalse_ReturnsFalse() {
        assertFalse(leftPadFalseInfo.isLeftPad(), "When leftPad is supplied as false in the full‑argument constructor, isLeftPad() must return false.");
    }

    @Test
    @DisplayName("setLeftPad(boolean) correctly updates the leftPad flag")
    void setLeftPad_UpdatesFlagCorrectly() {
        // pre‑condition: default leftPad is true
        assertTrue(defaultInfo.isLeftPad(), "Pre‑condition: default leftPad should be true.");
        // change to false
        defaultInfo.setLeftPad(false);
        assertFalse(defaultInfo.isLeftPad(), "After calling setLeftPad(false), isLeftPad() must return false.");
        // change back to true
        defaultInfo.setLeftPad(true);
        assertTrue(defaultInfo.isLeftPad(), "After calling setLeftPad(true), isLeftPad() must return true again.");
    }

    /**
     * Parameterised test that executes each scenario from {@link #leftPadScenarios()}.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("leftPadScenarios")
    void isLeftPad_ParameterizedScenarios(ArgumentsHolder holder) {
        // Arrange – fresh instance for each scenario
        FormatInfo info = new FormatInfo();
        // Act – apply the scenario's mutation
        holder.mutation.accept(info);
        // Assert – verify the expected value
        assertEquals(holder.expected, info.isLeftPad(), holder.description);
    }

    @Test
    @DisplayName("isLeftPad() reflects the value set on an object returned by valueOf(String) (static mock)")
    void isLeftPad_ValueOfStaticMock() {
        // Create a custom FormatInfo where leftPad = false
        FormatInfo mockedInfo = new FormatInfo();
        mockedInfo.setLeftPad(false);
        // Mock the static factory method
        try (MockedStatic<FormatInfo> mockedStatic = mockStatic(FormatInfo.class)) {
            mockedStatic.when(() -> FormatInfo.valueOf("anyString")).thenReturn(mockedInfo);
            // Invoke the static method – it returns our pre‑configured instance
            FormatInfo infoFromFactory = FormatInfo.valueOf("anyString");
            // Verify that the returned instance is indeed the mocked one
            assertSame(mockedInfo, infoFromFactory, "The static mock should return the pre‑configured FormatInfo instance.");
            // Finally, assert that isLeftPad reflects the state we set (false)
            assertFalse(infoFromFactory.isLeftPad(), "The isLeftPad() result must match the leftPad flag of the mocked instance.");
        }
    }
}
