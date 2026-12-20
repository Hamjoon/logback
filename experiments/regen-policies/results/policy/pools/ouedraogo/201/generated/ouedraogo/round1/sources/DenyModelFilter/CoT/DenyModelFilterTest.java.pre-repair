package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DenyModelFilterTest {

    /**
     * Helper subclass used to test the “subclass” edge case.
     */
    private static class SubModel extends Model {
        // No additional behaviour – just a distinct runtime class.
    }

    /**
     * Verify that when the model class exactly matches the denied type,
     * the filter returns {@link FilterReply#DENY}.
     */
    @Test
    public void decide_returnsDeny_whenModelClassMatchesDeniedType() {
        // Arrange: deny Model.class
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model(); // runtime class is Model

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertThat(reply, is(FilterReply.DENY));
    }

    /**
     * Verify that a model whose class differs from the denied type results
     * in {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void decide_returnsNeutral_whenModelClassDiffers() {
        // Arrange: deny Model.class but supply a subclass instance
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        SubModel subModel = new SubModel(); // runtime class is SubModel

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert
        assertThat(reply, is(FilterReply.NEUTRAL));
    }

    /**
     * Verify that when the denied type is a subclass and the supplied model
     * is its superclass, the filter does **not** deny (returns NEUTRAL).
     */
    @Test
    public void decide_returnsNeutral_whenDeniedTypeIsSubclassAndModelIsSuperclass() {
        // Arrange: deny SubModel.class but give a plain Model instance
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model(); // superclass of SubModel

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertThat(reply, is(FilterReply.NEUTRAL));
    }

    /**
     * Verify that passing a {@code null} model throws a {@link NullPointerException}.
     * The current implementation does not guard against null, so this is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void decide_throwsNullPointerException_whenModelIsNull() {
        // Arrange
        DenyModelFilter filter = new DenyModelFilter(Model.class);

        // Act – should throw NPE
        filter.decide(null);
    }
}
