package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to verify that
     * {@link AllowModelFilter} uses *reference* equality (==) and not
     * {@code instanceof}.
     */
    private static class SubModel extends Model {
        // No additional behaviour required for the tests.
    }

    /**
     * When the model's runtime class is exactly the allowed type,
     * {@code decide} must return {@link FilterReply#ACCEPT}.
     */
    @Test
    public void testDecideAcceptsExactMatch() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model(); // runtime class is Model.class

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("Exact type match should be ACCEPT", FilterReply.ACCEPT, reply);
    }

    /**
     * When the model's runtime class differs from the allowed type,
     * even if it is a subclass, {@code decide} must return {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideNeutralForDifferentClass() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        SubModel subModel = new SubModel(); // runtime class is SubModel.class

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert
        assertEquals("Subclass should be treated as different type -> NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * If the filter is constructed with a {@code null} allowed type,
     * any non‑null model should be treated as not matching and the result
     * must be {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideNeutralWhenAllowedTypeIsNull() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(null);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("Null allowed type should never match -> NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Passing a {@code null} model to {@code decide} results in a
     * {@link NullPointerException} because the implementation dereferences
     * {@code model.getClass()} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model nullModel = null;

        // Act
        filter.decide(nullModel);

        // Assert is handled by the {@code expected} attribute.
    }

    /**
     * Verify that the filter works correctly when the allowed type is a
     * subclass of {@link Model}. Only instances of that exact subclass are
     * accepted.
     */
    @Test
    public void testDecideWithSubclassAsAllowedType() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        SubModel subModel = new SubModel();
        Model plainModel = new Model();

        // Act & Assert
        assertEquals("Exact subclass match should be ACCEPT",
                FilterReply.ACCEPT, filter.decide(subModel));

        assertEquals("Base class instance should be NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(plainModel));
    }
}
