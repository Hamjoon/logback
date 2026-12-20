package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getBeanDescriptionCache_Test {

    /**
     * Mocked Logback context – used only as a dependency for the MIC constructor.
     */
    @Mock
    Context mockContext;

    /**
     * The instance under test.
     */
    ModelInterpretationContext mic;

    /**
     * A second instance created via the copy‑constructor – used for a distinct test case.
     */
    ModelInterpretationContext micCopy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test.
        mic = new ModelInterpretationContext(mockContext);
        // Create a copy using the copy‑constructor to verify independent cache creation.
        micCopy = new ModelInterpretationContext(mic);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references – helps the GC in long test suites.
        mic = null;
        micCopy = null;
    }

    /**
     * Verify that {@code getBeanDescriptionCache()} returns a non‑null instance and that
     * repeated calls return the exact same object (i.e. the cache is stored, not recreated).
     */
    @Test
    void getBeanDescriptionCache_returnsSameInstance() {
        BeanDescriptionCache firstCall = mic.getBeanDescriptionCache();
        BeanDescriptionCache secondCall = mic.getBeanDescriptionCache();
        assertNotNull(firstCall, "BeanDescriptionCache should never be null after construction");
        assertSame(firstCall, secondCall, "Subsequent calls must return the same cache instance");
    }

    /**
     * Ensure that a MIC created via the copy‑constructor gets its own independent
     * {@link BeanDescriptionCache}. The original and the copy must not share the same cache
     * instance because each MIC should manage its own cache lifecycle.
     */
    @Test
    void copyConstructor_createsIndependentCache() {
        BeanDescriptionCache originalCache = mic.getBeanDescriptionCache();
        BeanDescriptionCache copyCache = micCopy.getBeanDescriptionCache();
        assertNotNull(copyCache, "Copy's BeanDescriptionCache must be initialised");
        assertNotSame(originalCache, copyCache, "Copy constructor should create a new BeanDescriptionCache, not reuse the original");
    }

    /**
     * Simple sanity check that the cache returned by the MIC is the same object that was
     * created inside the constructor (i.e. the constructor correctly wired the dependency).
     * This uses reflection only as a last resort to peek the private field – it does **not**
     * invoke any private methods of the target class.
     */
    @Test
    void beanDescriptionCache_isCorrectlyInitialisedWithContext() throws Exception {
        // Use reflection to obtain the private field for verification purposes only.
        var field = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
        field.setAccessible(true);
        BeanDescriptionCache internalCache = (BeanDescriptionCache) field.get(mic);
        assertSame(internalCache, mic.getBeanDescriptionCache(), "Public getter must return the exact instance stored in the private field");
    }
}
