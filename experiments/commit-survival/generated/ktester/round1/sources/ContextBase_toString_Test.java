package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ContextBase_toString_Test{

    private ContextBase context;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ContextBase instance before each test
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        context = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void toStringReturnsNullWhenNameNotSet() {
        // By default the name field is null
        assertNull(context.toString(), "toString() should return null when name is not set");
    }

    @Test
    void toStringReturnsNameAfterSet() {
        String expectedName = "myContext";
        context.setName(expectedName);
        assertEquals(expectedName, context.toString(),
                "toString() should return the name that was set via setName()");
    }

    @Test
    void toStringRemainsUnchangedAfterFailedRename() {
        String firstName = "first";
        context.setName(firstName);

        // Attempt to rename – should throw IllegalStateException
        Assertions.assertThrows(IllegalStateException.class, () -> context.setName("second"));

        // The name (and therefore toString()) must remain the original one
        assertEquals(firstName, context.toString(),
                "toString() should still return the original name after a failed rename attempt");
    }
}