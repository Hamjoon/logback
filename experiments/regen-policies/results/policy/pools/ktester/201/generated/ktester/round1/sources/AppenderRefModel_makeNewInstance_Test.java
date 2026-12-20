package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderRefModel_makeNewInstance_Test {

    private AppenderRefModel original;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance that will be used as the source for makeNewInstance()
        original = new AppenderRefModel();
        // Optionally set a field to verify that the new instance does not inherit it
        original.setRef("someRef");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up the instance reference
        original = null;
    }

    /**
     * Parameter source that drives the two scenarios described in the JSON test cases:
     * <ul>
     *   <li>original.ref is left {@code null}</li>
     *   <li>original.ref is set to a non‑null value</li>
     * </ul>
     *
     * @return a stream of arguments where the first element indicates whether the
     *         {@code ref} property should be set on the original instance before
     *         invoking {@code makeNewInstance()}.
     */
    private static Stream<Arguments> provideRefState() {
        return Stream.of(Arguments.of(false, "original.ref is null"), Arguments.of(true, "original.ref is a non‑null value"));
    }

    @Test
    void makeNewInstance_returnsNewAppenderRefModel() {
        // when
        AppenderRefModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(original, newInstance, "makeNewInstance() should return a distinct object");
        assertTrue(newInstance instanceof AppenderRefModel, "Returned object should be of type AppenderRefModel");
        // The newly created instance should have its fields in the default state
        // (i.e., ref should be null because the constructor does not initialise it)
        assertNull(newInstance.getRef(), "New instance should have a null 'ref' field by default");
    }

    /**
     * Verifies that {@code makeNewInstance()} always returns a fresh {@link AppenderRefModel}
     * with default state, regardless of the state of the source object.
     *
     * @param setRef   {@code true} to set a non‑null {@code ref} on the original instance,
     *                 {@code false} to leave it {@code null}
     * @param _desc    a human‑readable description (used only for test naming)
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideRefState")
    void makeNewInstance_returnsFreshObjectWithDefaultState(boolean setRef, String _desc) {
        // Arrange: optionally give the original object a non‑null ref
        if (setRef) {
            original.setRef("someRef");
        }
        // Act: create a new instance via the protected factory method
        AppenderRefModel newInstance = original.makeNewInstance();
        // Assert: the new instance is a distinct object of the correct type
        assertNotNull(newInstance, "makeNewInstance() should never return null");
        assertNotSame(original, newInstance, "makeNewInstance() must return a different object than the caller");
        assertTrue(newInstance instanceof AppenderRefModel, "Returned object should be of type AppenderRefModel");
        // The newly created instance must have its fields in the default state.
        // Specifically, the 'ref' field should be null because the constructor does not set it.
        assertNull(newInstance.getRef(), "New instance should have a null 'ref' field regardless of the caller's state");
    }
}
