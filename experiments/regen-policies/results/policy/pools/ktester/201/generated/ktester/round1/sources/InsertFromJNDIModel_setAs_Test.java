package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_setAs_Test{

    private InsertFromJNDIModel model;

    /** 
     * Executed once before all tests. 
     * No global resources are required for this test class, 
     * but the method is kept for symmetry and future extensions. 
     */
    @BeforeAll
    static void setupBeforeAll() {
        // No global initialization needed.
    }

    /**
     * Executed before each test method.
     * Creates a fresh instance of {@link InsertFromJNDIModel} for isolation.
     */
    @BeforeEach
    void setupBeforeEach() {
        model = new InsertFromJNDIModel();
    }

    /**
     * Executed after each test method.
     * Clears the reference to help garbage collection and to ensure
     * no accidental state leak between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /**
     * Executed once after all tests have run.
     * No global cleanup is required at the moment.
     */
    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup needed.
    }

    /**
     * Verifies that {@code setAs(String)} correctly stores the provided value
     * and that {@link InsertFromJNDIModel#getAs()} returns the same value.
     */
    @Test
    void shouldStoreProvidedAsValue() {
        // given
        String expectedAs = "myResource";

        // when
        model.setAs(expectedAs);

        // then
        assertEquals(expectedAs, model.getAs(),
                "The value set via setAs should be returned by getAs");
    }

    /**
     * Verifies that {@code setAs(String)} can handle {@code null} without throwing
     * an exception and that {@link InsertFromJNDIModel#getAs()} returns {@code null}
     * in that case. This reflects the simple assignment behaviour of the method.
     */
    @Test
    void shouldAllowNullAsValue() {
        // given
        String expectedAs = null;

        // when
        model.setAs(expectedAs);

        // then
        assertNull(model.getAs(),
                "When null is passed to setAs, getAs should return null");
    }
}