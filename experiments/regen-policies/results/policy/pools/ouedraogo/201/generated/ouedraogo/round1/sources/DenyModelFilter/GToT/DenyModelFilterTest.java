package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DenyModelFilter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal behaviour – DENY when the model class matches the denied type,
 *       NEUTRAL otherwise;</li>
 *   <li>edge cases – {@code null} arguments for the model and for the denied
 *       type;</li>
 *   <li>type‑safety – a subclass of {@link Model} must not be denied when the
 *       denied type is the base {@code Model} class (the filter uses reference
 *       equality, not {@code instanceof}).</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; real {@link Model} instances (and a simple
 * concrete subclass) are created directly.</p>
 */
public class DenyModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to verify that the filter
     * checks the exact runtime class, not assignability.
     */
    private static class SubModel extends Model {
        // No additional behaviour required for the tests.
    }

    /**
     * Verify that the filter returns {@link FilterReply#DENY} when the model’s
     * runtime class is exactly the denied type supplied to the filter.
     */
    @Test
    public void testDecideDeniesExactModelClass() {
        // DenyModelFilter constructed to deny the plain Model class.
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model(); // runtime class is Model.class

        FilterReply reply = filter.decide(model);
        assertEquals("When model class matches denied type, reply must be DENY",
                FilterReply.DENY, reply);
    }

    /**
     * Verify that the filter returns {@link FilterReply#NEUTRAL} when the model’s
     * runtime class does **not** match the denied type.
     */
    @Test
    public void testDecideNeutralForDifferentClass() {
        // DenyModelFilter constructed to deny SubModel, but we pass a plain Model.
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model(); // runtime class is Model.class, not SubModel.class

        FilterReply reply = filter.decide(model);
        assertEquals("When model class differs from denied type, reply must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that a subclass instance is **not** denied when the denied type is
     * the base {@code Model} class. The filter uses reference equality (==) on
     * {@code Class} objects, not {@code instanceof}.
     */
    @Test
    public void testDecideNeutralWhenSubclassProvided() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model subModel = new SubModel(); // runtime class is SubModel.class

        FilterReply reply = filter.decide(subModel);
        assertEquals("Subclass should not be denied when only the base class is denied",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that a {@code null} denied type does not cause a {@link NullPointerException}
     * and results in a {@link FilterReply#NEUTRAL} decision for any non‑null model.
     */
    @Test
    public void testDecideNeutralWhenDeniedTypeIsNull() {
        DenyModelFilter filter = new DenyModelFilter(null);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("When denied type is null, decision must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that passing a {@code null} model to {@link DenyModelFilter#decide(Model)}
     * results in a {@link NullPointerException}. This matches the current
     * implementation which dereferences the argument without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        filter.decide(null); // should throw NPE
    }
}
