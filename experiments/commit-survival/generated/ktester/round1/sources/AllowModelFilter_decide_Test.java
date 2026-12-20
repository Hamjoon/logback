package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AllowModelFilter_decide_Test {

    private AllowModelFilter filter;

    /**
     * A simple concrete {@link Model} implementation used for testing.
     */
    static class DummyModel extends Model {
        // No additional behavior needed for the test.
    }

    /**
     * Another concrete {@link Model} implementation that does NOT match the allowed type.
     */
    static class OtherModel extends Model {
        // No additional behavior needed for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the filter to accept DummyModel instances.
        filter = new AllowModelFilter(DummyModel.class);
    }

    @Test
    void decide_returnsAccept_whenModelClassMatchesAllowedType() {
        // given
        Model model = new DummyModel();
        // when
        FilterReply reply = filter.decide(model);
        // then
        assertEquals(FilterReply.ACCEPT, reply, "Filter should ACCEPT when the model class matches the allowed type.");
    }

    @Test
    void decide_returnsNeutral_whenModelClassDoesNotMatchAllowedType() {
        // given
        Model model = new OtherModel();
        // when
        FilterReply reply = filter.decide(model);
        // then
        assertEquals(FilterReply.NEUTRAL, reply, "Filter should return NEUTRAL when the model class does not match the allowed type.");
    }

    /**
     * {@code null} is not a valid argument for {@link AllowModelFilter#decide(Model)}.
     * The method dereferences the argument, so a {@link NullPointerException} is expected.
     */
    @Test
    void decide_throwsNullPointerException_whenModelIsNull() {
        // given
        Model nullModel = null;
        // when / then
        assertThrows(NullPointerException.class, () -> filter.decide(nullModel), "Passing a null Model should throw NullPointerException because the method calls model.getClass().");
    }
}
