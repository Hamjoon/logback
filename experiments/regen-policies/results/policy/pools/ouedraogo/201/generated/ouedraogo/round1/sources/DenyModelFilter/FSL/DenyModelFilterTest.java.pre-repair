package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link DenyModelFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Exact type match → {@link FilterReply#DENY}</li>
 *   <li>Different type (including subclasses) → {@link FilterReply#NEUTRAL}</li>
 *   <li>Null {@code Model} argument results in {@link NullPointerException}</li>
 * </ul>
 */
public class DenyModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to verify that
     * {@code DenyModelFilter} uses reference equality (==) rather than
     * {@code instanceof}.
     */
    private static class SubModel extends Model {
        // No additional behaviour required for the tests.
    }

    @Test
    public void shouldDenyWhenModelClassMatchesExactly() {
        // Arrange: filter that denies the exact Model class
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertThat(reply, is(FilterReply.DENY));
    }

    @Test
    public void shouldBeNeutralWhenModelClassDoesNotMatch() {
        // Arrange: filter that denies a different class (SubModel)
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model(); // plain Model, not a SubModel

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertThat(reply, is(FilterReply.NEUTRAL));
    }

    @Test
    public void shouldBeNeutralWhenModelIsSubclassOfDeniedType() {
        // Arrange: filter that denies the base Model class
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model subModel = new SubModel(); // subclass instance

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert – because the implementation uses ==, a subclass is not denied
        assertThat(reply, is(FilterReply.NEUTRAL));
    }

    @Test
    public void shouldDenyWhenSubclassIsExactlyTheDeniedType() {
        // Arrange: filter that denies SubModel specifically
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model subModel = new SubModel();

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert
        assertThat(reply, is(FilterReply.DENY));
    }

    @Test(expected = NullPointerException.class)
    public void shouldThrowNullPointerExceptionWhenModelIsNull() {
        // Arrange
        DenyModelFilter filter = new DenyModelFilter(Model.class);

        // Act – this should throw NPE because the implementation calls model.getClass()
        filter.decide(null);
    }
}
