package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class DenyModelFilter_decide_Test {

    /**
     * The filter under test.
     */
    private DenyModelFilter filter;

    /**
     * The class that the filter should deny.
     */
    private Class<? extends Model> deniedModelType;

    /**
     * Simple concrete implementation of {@link Model} used for testing.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required for the test.
    }

    /**
     * Another concrete implementation of {@link Model} used for testing.
     */
    private static class AnotherModel extends Model {
        // No additional behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use DummyModel as the type that must be denied.
        deniedModelType = DummyModel.class;
        filter = new DenyModelFilter(deniedModelType);
    }

    @Test
    void shouldReturnDenyWhenModelClassMatchesDeniedType() {
        // given
        Model model = new DummyModel();
        // when
        FilterReply reply = filter.decide(model);
        // then
        assertEquals(FilterReply.DENY, reply, "Filter should return DENY when the model class matches the denied type");
    }

    @Test
    void shouldReturnNeutralWhenModelClassDoesNotMatchDeniedType() {
        // given
        Model model = new AnotherModel();
        // when
        FilterReply reply = filter.decide(model);
        // then
        assertEquals(FilterReply.NEUTRAL, reply, "Filter should return NEUTRAL when the model class does not match the denied type");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenModelIsNull() {
        // when / then
        assertThrows(NullPointerException.class, () -> filter.decide(null), "Passing a null Model should throw NullPointerException because decide() calls getClass() on the argument");
    }
}