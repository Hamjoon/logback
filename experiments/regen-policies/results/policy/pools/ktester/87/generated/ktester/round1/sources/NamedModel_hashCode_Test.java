package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NamedModel_hashCode_Test {

    private NamedModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Assuming a public no‑arg constructor exists.
        model = new NamedModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference for GC; not strictly required but keeps the pattern clear.
        model = null;
    }

    /**
     * Verify that the hash code is correctly calculated when the {@code name}
     * property is {@code null}.
     */
    @Test
    void hashCode_nullName() {
        // Given
        model.setName(null);
        // When
        int actual = model.hashCode();
        // Then
        // super.hashCode()
        int superHash = ((Model) model).hashCode();
        int expected = 31 * superHash + Objects.hash((String) null);
        assertEquals(expected, actual, "hashCode should combine super hash and a null name correctly");
    }

    /**
     * Verify that the hash code incorporates a non‑null {@code name} value.
     */
    @Test
    void hashCode_nonNullName() {
        // Given
        String name = "testModel";
        model.setName(name);
        // When
        int actual = model.hashCode();
        // Then
        // super.hashCode()
        int superHash = ((Model) model).hashCode();
        int expected = 31 * superHash + Objects.hash(name);
        assertEquals(expected, actual, "hashCode should combine super hash and the provided name correctly");
    }

    /**
     * Ensure that repeated invocations of {@code hashCode()} return the same value
     * as long as the object's state does not change.
     */
    @Test
    void hashCode_consistency() {
        // Given
        model.setName("consistent");
        // When
        int first = model.hashCode();
        int second = model.hashCode();
        // Then
        assertEquals(first, second, "hashCode should be consistent across multiple calls");
    }
}
