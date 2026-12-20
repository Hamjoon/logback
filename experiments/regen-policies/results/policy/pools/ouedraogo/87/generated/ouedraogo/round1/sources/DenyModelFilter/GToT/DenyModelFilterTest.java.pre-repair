package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DenyModelFilter}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>normal behaviour – DENY when the model class matches the denied type</li>
 *   <li>neutral behaviour – when the model class does not match</li>
 *   <li>neutral behaviour – when the denied type is {@code null}</li>
 *   <li>exception handling – {@code NullPointerException} when the supplied model is {@code null}</li>
 * </ul>
 * </p>
 */
public class DenyModelFilterTest {

    /**
     * Helper subclass of {@link Model} used to verify that {@code ==} (exact class) is used
     * rather than {@code instanceof}.
     */
    private static class SubModel extends Model {
        // No extra behaviour needed for the tests
    }

    /**
     * Verify that {@code decide} returns {@link FilterReply#DENY} when the model's
     * runtime class is exactly the denied type supplied to the filter.
     */
    @Test
    public void testDecideDeniesExactType() {
        // denied type = Model.class, model instance = new Model()
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("Should deny when model class matches denied type", FilterReply.DENY, reply);
    }

    /**
     * Verify that {@code decide} returns {@link FilterReply#NEUTRAL} when the model's
     * runtime class differs from the denied type (even if the model is a subclass of the denied type).
     */
    @Test
    public void testDecideNeutralWhenDifferentType() {
        // denied type = Model.class, model instance = SubModel (a subclass)
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model subModel = new SubModel();

        FilterReply reply = filter.decide(subModel);
        assertEquals("Should be neutral when model class is a subclass of denied type", FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that {@code decide} returns {@link FilterReply#NEUTRAL} when the
     * denied type provided to the filter is {@code null}. The implementation
     * compares with {@code ==}, so a {@code null} denied type never matches.
     */
    @Test
    public void testDecideNeutralWhenDeniedTypeIsNull() {
        DenyModelFilter filter = new DenyModelFilter(null);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("Should be neutral when deniedModelType is null", FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that a {@code NullPointerException} is thrown when {@code decide}
     * receives a {@code null} model. The method dereferences {@code model}
     * without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        filter.decide(null); // should throw NPE
    }

    /**
     * Verify that {@code decide} returns {@link FilterReply#DENY} when the denied
     * type is a subclass and the supplied model is an instance of that exact subclass.
     */
    @Test
    public void testDecideDeniesExactSubclass() {
        // denied type = SubModel.class, model instance = SubModel
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model subModel = new SubModel();

        FilterReply reply = filter.decide(subModel);
        assertEquals("Should deny when model class matches exact subclass type", FilterReply.DENY, reply);
    }
}
