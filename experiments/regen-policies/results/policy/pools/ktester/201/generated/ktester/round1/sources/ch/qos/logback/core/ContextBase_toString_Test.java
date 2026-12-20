package ch.qos.logback.core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_toString_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up.
        context = null;
    }

    /**
     * Provides a stream of name values together with the expected result
     * of {@code ContextBase.toString()} after the name has been set.
     * The cases cover empty strings, special characters and Unicode.
     */
    private static Stream<Arguments> nameProvider() {
        return Stream.of(Arguments.of("", ""), Arguments.of("Context-123_@#", "Context-123_@#"), Arguments.of("コンテキスト", "コンテキスト"));
    }

    @Test
    void toStringReturnsNullWhenNameNotSet() {
        // When: toString() is invoked on a freshly created ContextBase
        String result = context.toString();
        // Then: it should return null (the default value of the name field)
        assertNull(result, "toString() should return null when name has not been set");
    }

    @Test
    void toStringReturnsNameAfterSetName() {
        String expectedName = "myContext";
        context.setName(expectedName);
        String result = context.toString();
        assertEquals(expectedName, result, "toString() should return the context name");
    }

    @Test
    void toStringRemainsUnchangedAfterRenameAttemptFails() {
        String initialName = "initial";
        context.setName(initialName);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.setName("newName"));
        assertEquals(initialName, context.toString(), "toString() should still return the original name after a failed rename attempt");
        assertNotNull(thrown);
    }

    @ParameterizedTest(name = "toString should return \"{1}\" after setName(\"{0}\")")
    @MethodSource("nameProvider")
    void toStringReturnsProvidedName(String inputName, String expected) {
        context.setName(inputName);
        String result = context.toString();
        assertEquals(expected, result, () -> "Expected toString() to return the name that was set");
    }

    @Test
    void toStringReturnsNullAfterReset() {
        context.setName("willBeReset");
        context.reset();
        assertNull(context.toString(), "toString() should return null after the context has been reset");
    }

    @Test
    void toStringReturnsNameAfterResetAndSetAgain() {
        context.setName("temp");
        context.reset();
        String newName = "AfterReset";
        context.setName(newName);
        assertEquals(newName, context.toString(), "toString() should return the name set after a reset");
    }

    @Test
    void toStringAllowsRenamingAfterExplicitResetBetweenSets() {
        String firstName = "FirstName";
        String secondName = "SecondName";
        context.setName(firstName);
        // clears the previous name
        context.reset();
        context.setName(secondName);
        assertEquals(secondName, context.toString(), "toString() should return the most recent name after a reset between sets");
    }

    @Test
    void toStringThrowsWhenSettingNameTwiceWithoutReset() {
        context.setName("Initial");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.setName("Another"));
        assertNotNull(ex, "Expected IllegalStateException when setting name twice without reset");
        assertEquals("Initial", context.toString(), "toString() should still return the original name after failed second setName");
    }

    /**
     * In the current Logback implementation {@link ContextBase#reset()} does **not**
     * clear the context name. Therefore after a reset the name remains unchanged.
     */
    @Test
    void toStringNameUnchangedAfterReset() {
        context.setName("willBeReset");
        context.reset();
        assertEquals("willBeReset", context.toString(), "toString() should still return the original name after a reset");
    }

    /**
     * After a reset the name is still set, so attempting to set a new name should
     * fail with {@link IllegalStateException}. The original name must stay intact.
     */
    @Test
    void toStringFailsRenamingAfterReset() {
        String firstName = "FirstName";
        context.setName(firstName);
        // clears internal maps but not the name
        context.reset();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.setName("SecondName"));
        assertNotNull(ex);
        assertEquals(firstName, context.toString(), "toString() should still return the original name after a failed rename attempt post‑reset");
    }

    /**
     * Verifies that after a reset, trying to set a new name again is prohibited.
     */
    @Test
    void toStringNameUnchangedAfterResetAndSetAttempt() {
        context.setName("temp");
        context.reset();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.setName("AfterReset"));
        assertNotNull(ex);
        assertEquals("temp", context.toString(), "toString() should still return the original name after a failed second setName");
    }
}
