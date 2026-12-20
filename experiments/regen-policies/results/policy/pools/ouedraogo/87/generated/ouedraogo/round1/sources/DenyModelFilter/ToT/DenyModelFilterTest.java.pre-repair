package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to verify that the
     * {@code ==} comparison inside {@link DenyModelFilter#decide(Model)}
     * does not treat subclasses as the denied type.
     */
    private static class SubModel extends Model {
        // No extra behaviour needed for the test
    }

    /**
     * Typical use‑case: the filter is configured to deny a concrete {@link Model}
     * type and should return {@link FilterReply#DENY} for instances of that type.
     */
    @Test
    public void testDecideDeniesExactModelType() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model(); // exact type = Model.class
        FilterReply reply = filter.decide(model);
        assertEquals("Exact type should be denied", FilterReply.DENY, reply);
    }

    /**
     * Edge case: the model is a subclass of the denied type.
     * The implementation uses reference equality (==) so a subclass must be
     * treated as {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideNeutralForSubclass() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model subModel = new SubModel(); // subclass of Model
        FilterReply reply = filter.decide(subModel);
        assertEquals("Subclass should be neutral", FilterReply.NEUTRAL, reply);
    }

    /**
     * Edge case: the filter is constructed with a {@code null} denied type.
     * The comparison {@code model.getClass() == null} is always false, therefore
     * the result must be {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideNeutralWhenDeniedTypeIsNull() {
        DenyModelFilter filter = new DenyModelFilter(null);
        Model model = new Model();
        FilterReply reply = filter.decide(model);
        assertEquals("Null denied type should result in neutral", FilterReply.NEUTRAL, reply);
    }

    /**
     * Error scenario: {@code decide(null)} should throw a {@link NullPointerException}
     * because the implementation dereferences the argument without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        filter.decide(null); // expected NPE
    }

    /**
     * Additional verification: when the denied type is a concrete subclass,
     * only instances of that exact subclass are denied.
     */
    @Test
    public void testDecideDeniesOnlyExactSubclass() {
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model exact = new SubModel();
        Model other = new Model();

        assertEquals("Exact subclass should be denied",
                FilterReply.DENY, filter.decide(exact));

        assertEquals("Other model type should be neutral",
                FilterReply.NEUTRAL, filter.decide(other));
    }
}
