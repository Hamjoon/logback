package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link LayoutBase#getContentType()}.
 *
 * <p>The {@code LayoutBase} class LayoutBase_getContentType_Test, therefore we instantiate an
 * anonymous concrete subclass for the purpose of testing. No external
 * dependencies are required for this method.</p>
 */
class LayoutBase_getContentType_Test {

    /** Instance of a concrete {@code LayoutBase} used in the tests. */
    private LayoutBase<Object> layout;

    /** Runs once before all tests. */
    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    /** Runs before each test method. */
    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract class.
        layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for the getContentType test.
                return null;
            }
        };
    }

    /** Runs after each test method. */
    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help garbage collection.
        layout = null;
    }

    /** Runs once after all tests. */
    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    /** Verifies that {@code getContentType()} returns the expected constant. */
    @Test
    void getContentType_returnsTextPlain() {
        // Given – the layout instance is already created in @BeforeEach

        // When
        String contentType = layout.getContentType();

        // Then
        assertEquals("text/plain", contentType,
                "LayoutBase#getContentType should return \"text/plain\"");
    }
}