package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowModelFilterTest {

    /**
     * Helper subclass of Model used to verify that AllowModelFilter
     * performs a strict class equality check (==) and not an instanceof check.
     */
    private static class SubModel extends Model {
        // No additional behaviour needed for the test
    }

    /**
     * Verify that the constructor stores the allowed model type correctly and that
     * decide() returns ACCEPT when the model instance is of the exact allowed type.
     */
    @Test
    public void testDecideAcceptWhenExactMatch() {
        // Arrange: allowed type is Model.class
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("When the model class matches the allowed type, ACCEPT should be returned",
                     FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that decide() returns NEUTRAL when the model instance is of a different
     * class than the allowed type.
     */
    @Test
    public void testDecideNeutralWhenDifferentClass() {
        // Arrange: allowed type is Model.class, but we pass a subclass instance
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        SubModel subModel = new SubModel();

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert
        assertEquals("When the model class differs from the allowed type, NEUTRAL should be returned",
                     FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that a subclass of the allowed type does NOT cause ACCEPT,
     * because the implementation uses == (exact class match) rather than instanceof.
     */
    @Test
    public void testDecideNeutralWhenSubclassNotExactMatch() {
        // Arrange: allowed type is SubModel.class, but we pass a Model instance
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("A model that is a superclass of the allowed type should result in NEUTRAL",
                     FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify behavior when the allowed model type supplied to the constructor is null.
     * The filter should treat every model as non‑matching and therefore return NEUTRAL.
     */
    @Test
    public void testDecideNeutralWhenAllowedTypeIsNull() {
        // Arrange: allowed type is null
        AllowModelFilter filter = new AllowModelFilter(null);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("When allowedModelType is null, any model should yield NEUTRAL",
                     FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that passing a null model to decide() triggers a NullPointerException,
     * because the implementation dereferences the argument without a null check.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model nullModel = null;

        // Act
        filter.decide(nullModel);

        // Exception is expected; no further assertions.
    }
}
