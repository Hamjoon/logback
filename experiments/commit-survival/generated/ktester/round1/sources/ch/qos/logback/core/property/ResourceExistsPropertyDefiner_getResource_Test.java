package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Tests for {@link ResourceExistsPropertyDefiner#getResource()}.
 *
 * The class ResourceExistsPropertyDefiner_getResource_Test{@link ResourceExistsPropertyDefiner#setResource(String)}
 * and returns it through {@link ResourceExistsPropertyDefiner#getResource()}.
 *
 * No external collaborators are required, therefore the test only verifies the basic getter/setter contract.
 */
@ExtendWith(MockitoExtension.class)
class ResourceExistsPropertyDefiner_getResource_Test {

    /** Instance of the class under test, created before each test method. */
    private ResourceExistsPropertyDefiner definer;

    /* --------------------------------------------------------------------- */
    /*  Lifecycle methods                                                    */
    /* --------------------------------------------------------------------- */

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise for this test class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        definer = new ResourceExistsPropertyDefiner();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – not strictly required but makes intent clear.
        definer = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    /* --------------------------------------------------------------------- */
    /*  Test cases                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    @DisplayName("getResource() returns null when no resource has been set")
    void getResource_returnsNullByDefault() {
        // Given – a freshly constructed definer (set up in @BeforeEach)

        // When
        String result = definer.getResource();

        // Then
        assertNull(result, "Expected getResource() to return null before any resource is set");
    }

    @Test
    @DisplayName("getResource() returns the value previously supplied via setResource(String)")
    void getResource_returnsValueProvidedBySetter() {
        // Given
        String expectedResource = "classpath:my/config/file.xml";
        definer.setResource(expectedResource);

        // When
        String actualResource = definer.getResource();

        // Then
        assertEquals(expectedResource, actualResource,
                "getResource() should return the exact string that was set via setResource()");
    }
}