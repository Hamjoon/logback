package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_isNamedDependeeStarted_Test {

    private ModelInterpretationContext mic;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation provided by Logback.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination
        mic = null;
        context = null;
    }

    private static Stream<Arguments> provideNamesPresentInStartedDependees() {
        return Stream.of(Arguments.of("database"), Arguments.of("Cache"));
    }

    private static Stream<Arguments> provideNamesAbsentFromStartedDependees() {
        return Stream.of(Arguments.of("messaging"), // case‑sensitive mismatch
        Arguments.of("DATABASE"));
    }

    @Test
    void isNamedDependeeStarted_returnsTrueWhenDependeeWasMarkedStarted() {
        // given
        String dependeeName = "myDependee";
        mic.markStartOfNamedDependee(dependeeName);
        // when
        boolean result = mic.isNamedDependeeStarted(dependeeName);
        // then
        assertTrue(result, "Expected isNamedDependeeStarted to return true for a started dependee");
    }

    @Test
    void isNamedDependeeStarted_returnsFalseWhenDependeeWasNotStarted() {
        // given
        String startedDependee = "startedDep";
        String notStartedDependee = "notStartedDep";
        mic.markStartOfNamedDependee(startedDependee);
        // when
        boolean result = mic.isNamedDependeeStarted(notStartedDependee);
        // then
        assertFalse(result, "Expected isNamedDependeeStarted to return false for a dependee that was never started");
    }

    @Test
    void isNamedDependeeStarted_returnsFalseForNullName() {
        // given
        mic.markStartOfNamedDependee("someDep");
        // when
        boolean result = mic.isNamedDependeeStarted(null);
        // then
        assertFalse(result, "Expected isNamedDependeeStarted to return false when the name argument is null");
    }

    @Test
    void isNamedDependeeStarted_isCaseSensitive() {
        // given
        String name = "CaseSensitiveDep";
        mic.markStartOfNamedDependee(name);
        // when
        boolean resultSameCase = mic.isNamedDependeeStarted(name);
        boolean resultDifferentCase = mic.isNamedDependeeStarted(name.toLowerCase());
        // then
        assertTrue(resultSameCase, "Expected true for exact case match");
        assertFalse(resultDifferentCase, "Expected false for different case (method should be case‑sensitive)");
    }

    /**
     * Group: Started dependees list contains the queried name.
     *
     * Both "database" and "Cache" are added to the started list before the
     * assertion. The test verifies that each of them is correctly reported
     * as started.
     */
    @ParameterizedTest(name = "[{index}] name=''{0}'' → expected=true")
    @MethodSource("provideNamesPresentInStartedDependees")
    void isNamedDependeeStarted_returnsTrueWhenNameIsInStartedDependees(String name) {
        // Arrange: add a couple of names (including the one under test) to the list.
        mic.markStartOfNamedDependee("database");
        mic.markStartOfNamedDependee("Cache");
        // Act
        boolean result = mic.isNamedDependeeStarted(name);
        // Assert
        assertTrue(result, () -> "Expected true because '" + name + "' was marked as started");
    }

    /**
     * Group: Started dependees list does NOT contain the queried name.
     *
     * The started list contains "database" and "Cache". The test checks that
     * names not present (including a case‑mismatched variant) return false.
     */
    @ParameterizedTest(name = "[{index}] name=''{0}'' → expected=false")
    @MethodSource("provideNamesAbsentFromStartedDependees")
    void isNamedDependeeStarted_returnsFalseWhenNameIsNotInStartedDependees(String name) {
        // Arrange: populate the list with known entries.
        mic.markStartOfNamedDependee("database");
        mic.markStartOfNamedDependee("Cache");
        // Act
        boolean result = mic.isNamedDependeeStarted(name);
        // Assert
        assertFalse(result, () -> "Expected false because '" + name + "' was NOT marked as started");
    }

    /**
     * Group: Edge cases and special inputs.
     *
     * <ul>
     *   <li>When the argument is {@code null} and no {@code null} entry exists – expect {@code false}.</li>
     *   <li>When a {@code null} entry has been added – expect {@code true} for a {@code null} argument.</li>
     * </ul>
     */
    @Test
    void isNamedDependeeStarted_returnsFalseForNullWhenNoNullEntryExists() {
        // Arrange: add a regular entry, but not null.
        mic.markStartOfNamedDependee("someDep");
        // Act
        boolean result = mic.isNamedDependeeStarted(null);
        // Assert
        assertFalse(result, "Expected false because the started list does not contain a null entry");
    }

    @Test
    void isNamedDependeeStarted_returnsTrueForNullWhenNullEntryWasAdded() {
        // Arrange: explicitly add a null entry.
        mic.markStartOfNamedDependee(null);
        // Act
        boolean result = mic.isNamedDependeeStarted(null);
        // Assert
        assertTrue(result, "Expected true because a null entry was added to the started list");
    }
}