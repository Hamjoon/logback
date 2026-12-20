package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DenyModelFilter_decide_Test {

    /**
     * The filter under test.
     */
    private DenyModelFilter filter;

    /**
     * A mock whose runtime class will be used as the denied type.
     */
    @Mock
    private Model deniedModelMock;

    private Model otherModel;

    /**
     * A concrete model that does **not** match the denied type.
     */
    private static class OtherModel extends Model {
        // Model is a marker‑type in Logback; no methods need to be implemented.
        // If Model ever adds abstract methods, provide trivial implementations here.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The class of the mock created by Mockito is a unique generated subclass.
        // We use that class as the type that should be denied.
        Class<? extends Model> deniedType = deniedModelMock.getClass();
        // Create the filter with the denied type.
        filter = new DenyModelFilter(deniedType);
        // Prepare a model instance that definitely has a different runtime class.
        otherModel = new OtherModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset references to help GC; not strictly necessary but keeps the pattern clean.
        filter = null;
        otherModel = null;
    }

    @Test
    void decide_ShouldReturnDeny_WhenModelClassMatchesDeniedType() {
        // GIVEN: a model whose runtime class is the denied type (the mock created above).
        // WHEN
        FilterReply reply = filter.decide(deniedModelMock);
        // THEN
        assertEquals(FilterReply.DENY, reply, "Filter should deny a model whose class matches the configured denied type.");
    }

    @Test
    void decide_ShouldReturnNeutral_WhenModelClassDoesNotMatchDeniedType() {
        // GIVEN: a model whose runtime class is different from the denied type (OtherModel instance).
        // WHEN
        FilterReply reply = filter.decide(otherModel);
        // THEN
        assertEquals(FilterReply.NEUTRAL, reply, "Filter should return NEUTRAL for models whose class does not match the denied type.");
    }

    @Test
    void decide_ShouldThrowNullPointerException_WhenModelIsNull() {
        // GIVEN: a null model reference.
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> filter.decide(null), "Passing a null Model to decide() should throw NullPointerException because the method dereferences model to call getClass().");
    }
}
