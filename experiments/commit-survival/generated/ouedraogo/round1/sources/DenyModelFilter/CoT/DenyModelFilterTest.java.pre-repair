/*
 * Public methods of DenyModelFilter:
 *   - FilterReply decide(Model model)
 *
 * The constructor DenyModelFilter(Class<? extends Model> deniedModelType) is package‑private.
 */

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyModelFilterTest {

    /**
     * Simple concrete subclass of Model used for edge‑case testing.
     */
    public static class SubModel extends Model {
        // No additional behaviour required for the tests.
    }

    /**
     * Basic test: when the denied type is Model.class and the supplied model
     * is exactly a Model instance, the filter must return FilterReply.DENY.
     */
    @Test
    public void testDecideDeniesExactModelType() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model(); // plain Model instance
        FilterReply reply = filter.decide(model);
        assertEquals("Exact type should be denied", FilterReply.DENY, reply);
    }

    /**
     * Basic test: when the denied type is Model.class but the supplied model
     * is a subclass instance, the filter must return FilterReply.NEUTRAL
     * because the comparison uses reference equality (==), not instanceof.
     */
    @Test
    public void testDecideNeutralWhenSubclassNotDenied() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model subModel = new SubModel(); // subclass of Model
        FilterReply reply = filter.decide(subModel);
        assertEquals("Subclass should be neutral when base class is denied", FilterReply.NEUTRAL, reply);
    }

    /**
     * Basic test: when the denied type is a subclass (SubModel.class) and the
     * supplied model is exactly that subclass, the filter must return DENY.
     */
    @Test
    public void testDecideDeniesWhenSubclassIsDenied() {
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model subModel = new SubModel();
        FilterReply reply = filter.decide(subModel);
        assertEquals("Exact subclass type should be denied", FilterReply.DENY, reply);
    }

    /**
     * Basic test: when the denied type is a subclass (SubModel.class) but the
     * supplied model is a plain Model instance, the filter must return NEUTRAL.
     */
    @Test
    public void testDecideNeutralWhenDifferentModelType() {
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model();
        FilterReply reply = filter.decide(model);
        assertEquals("Different model type should be neutral", FilterReply.NEUTRAL, reply);
    }

    /**
     * Edge‑case test: passing a null Model to decide(...) should raise a
     * NullPointerException because the implementation dereferences the argument.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideWithNullModelThrowsNPE() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        filter.decide(null); // should throw NPE
    }

    /**
     * Edge‑case test: constructing the filter with a null deniedModelType.
     * The implementation does not guard against null, so any model should be
     * treated as not matching the denied type and the reply must be NEUTRAL.
     */
    @Test
    public void testConstructorWithNullDeniedTypeReturnsNeutral() {
        DenyModelFilter filter = new DenyModelFilter(null);
        Model model = new Model();
        FilterReply reply = filter.decide(model);
        assertEquals("When denied type is null, any model should be neutral", FilterReply.NEUTRAL, reply);
    }
}
