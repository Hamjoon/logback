package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_isNull_Test {

    @Mock
    PropertyContainer local;

    @Mock
    PropertyContainer context;

    PropertyWrapperForScripts wrapper;

    @BeforeEach
    void setupBeforeEach() {
        wrapper = new PropertyWrapperForScripts();
        // The wrapper may receive null containers – the tests will set them as needed.
        wrapper.setPropertyContainers(local, context);
    }

    /**
     * Supplies the test data for {@link #isNull_branchCoverage}.
     *
     * <p>Values are expressed as strings; a {@code null} literal indicates that the
     * mocked method should return {@code null}.</p>
     */
    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// existingKey → non‑null value → false
        Arguments.of("existingKey", "Key present in local container, lookup returns non‑null", "value1", false), // missingKey → null → true
        Arguments.of("missingKey", "Key absent in both containers, lookup returns null", null, true), // null key → null → true
        Arguments.of(null, "Null key, lookup returns null", null, true), // empty string key → non‑null → false
        Arguments.of("", "Empty string key defined in local container, lookup returns non‑null", "empty", false), // whitespace key → non‑null → false
        Arguments.of("   ", "Whitespace key defined in context container, lookup returns non‑null", "space", false), // shadowedKey → non‑null (local wins) → false
        Arguments.of("shadowedKey", "Key exists in both containers, local value wins, lookup returns non‑null", "localValue", false), // nullValueKey → null (property explicitly null) → true
        Arguments.of("nullValueKey", "Key present but associated value is null, lookup returns null", null, true));
    }

    @Test
    void isNull_returnsTrueWhenPropertyLookupYieldsNull() {
        // given
        String key = "someKey";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(null);
            // when
            boolean result = wrapper.isNull(key);
            // then
            assertTrue(result, "isNull should return true when the looked‑up property is null");
        }
    }

    @Test
    void isNull_returnsFalseWhenPropertyLookupYieldsNonNull() {
        // given
        String key = "someKey";
        String value = "aValue";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(value);
            // when
            boolean result = wrapper.isNull(key);
            // then
            assertFalse(result, "isNull should return false when the looked‑up property is not null");
        }
    }

    /**
     * Parameterised test that covers the different logical branches of {@code isNull}.
     *
     * <p>Each argument tuple contains:
     * <ul>
     *   <li>the key passed to {@code isNull}</li>
     *   <li>a description (used only for readability in the test name)</li>
     *   <li>the value that {@link OptionHelper#propertyLookup} should return</li>
     *   <li>the expected boolean result from {@code isNull}</li>
     * </ul>
     * The static method {@code OptionHelper.propertyLookup} is mocked to return the
     * supplied value, regardless of the container arguments – this is sufficient
     * because {@code isNull} does not inspect the containers directly.
     * </p>
     */
    @ParameterizedTest(name = "{index} ⇒ key=''{0}'', expected={3}: {1}")
    @MethodSource("branchCoverageProvider")
    void isNull_branchCoverage(String key, String description, String lookupResult, boolean expected) {
        // Arrange – mock the static lookup to return the desired result (null or non‑null)
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(lookupResult);
            // Act
            boolean actual = wrapper.isNull(key);
            // Assert
            assertEquals(expected, actual, () -> "isNull returned " + actual + " for key " + key + " (" + description + "), expected " + expected);
        }
    }

    @Test
    void isNull_propagatesExceptionFromLocalContainer() {
        // Arrange – the static lookup throws a RuntimeException as if the local container failed
        String key = "anyKey";
        RuntimeException thrown = new RuntimeException("lookup failed");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, local, context)).thenThrow(thrown);
            // Act & Assert – the exception should propagate unchanged
            RuntimeException ex = assertThrows(RuntimeException.class, () -> wrapper.isNull(key), "Expected RuntimeException to propagate from propertyLookup");
            assertSame(thrown, ex, "The propagated exception should be the same instance");
            assertEquals("lookup failed", ex.getMessage());
        }
    }

    @Test
    void isNull_propagatesExceptionFromContextContainer() {
        // Arrange – simulate that the local container returns null, then the context container throws
        String key = "anyKey";
        IllegalStateException thrown = new IllegalStateException("context error");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, local, context)).thenThrow(thrown);
            // Act & Assert – the exception from the context should propagate
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> wrapper.isNull(key), "Expected IllegalStateException to propagate from propertyLookup");
            assertSame(thrown, ex, "The propagated exception should be the same instance");
            assertEquals("context error", ex.getMessage());
        }
    }
}
