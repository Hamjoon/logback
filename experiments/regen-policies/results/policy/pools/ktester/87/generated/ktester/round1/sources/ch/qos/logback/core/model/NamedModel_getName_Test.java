package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link NamedModel#getName()}.
 *
 * <p>The class NamedModel_getName_Test, so the test only needs to
 * instantiate a {@link NamedModel} and verify the behaviour of {@code getName()}
 * under different conditions.</p>
 */
class NamedModel_getName_Test {

    /** Instance of the class under test created before each test method. */
    private NamedModel namedModel;

    /** Runs once before all tests. */
    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    /** Runs before each test method. */
    @BeforeEach
    void setupBeforeEach() {
        namedModel = new NamedModel();
    }

    /** Runs after each test method. */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        namedModel = null;
    }

    /** Runs once after all tests. */
    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    /** 
     * Verify that a newly created {@link NamedModel} returns {@code null}
     * when {@code getName()} is called before any name has been set.
     */
    @Test
    void getName_returnsNull_whenNameNotSet() {
        // given – the model is freshly created in {@link #setupBeforeEach()}
        // when
        String actual = namedModel.getName();
        // then
        assertNull(actual, "Expected getName() to return null when no name has been set");
    }

    /** 
     * Verify that after setting a name via {@code setName(String)} the same
     * value is returned by {@code getName()}.
     */
    @Test
    void getName_returnsSetValue() {
        // given
        String expectedName = "myModel";
        namedModel.setName(expectedName);
        // when
        String actual = namedModel.getName();
        // then
        assertEquals(expectedName, actual,
                "getName() should return the value that was previously set via setName()");
    }

    /** 
     * Verify that {@code getName()} returns the exact reference that was supplied
     * to {@code setName(String)} (i.e., it does not create a copy).
     */
    @Test
    void getName_returnsSameReference() {
        // given
        String mutableName = new StringBuilder("builder").toString(); // distinct object
        namedModel.setName(mutableName);
        // when
        String actual = namedModel.getName();
        // then
        assertSame(mutableName, actual,
                "getName() should return the same String instance that was set");
    }
}