package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DenyModelFilterTest {

    /**
     * Helper concrete subclass of {@link Model} used to verify behaviour when the
     * model instance is a subclass of the denied type.
     */
    private static class SubModel extends Model {
        // No additional behaviour required for the tests
    }

    /**
     * 1. Public method list extracted from {@link DenyModelFilter}
     *
     *  - {@code DenyModelFilter(Class<? extends Model> deniedModelType)}  // package‑private constructor
     *  - {@code FilterReply decide(Model model)}                         // implementation of ModelFilter
     */

    /**
     * Basic test: when the model's concrete class equals the denied type,
     * {@code decide} must return {@link FilterReply#DENY}.
     */
    @Test
    public void testDecideDeniesExactModelType() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model(); // concrete instance whose class is Model.class
        FilterReply reply = filter.decide(model);
        assertThat(reply, is(FilterReply.DENY));
    }

    /**
     * Basic test: when the model's concrete class does **not** equal the denied
     * type, {@code decide} must return {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideReturnsNeutralForDifferentModelType() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model subModel = new SubModel(); // subclass of Model
        FilterReply reply = filter.decide(subModel);
        assertThat(reply, is(FilterReply.NEUTRAL));
    }

    /**
     * Edge case: the denied type is a subclass, but the supplied model is the
     * superclass. The filter must return {@link FilterReply#NEUTRAL} because
     * {@code model.getClass()} is not exactly the denied type.
     */
    @Test
    public void testDecideNeutralWhenDeniedTypeIsSubclassButModelIsSuperClass() {
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model(); // super class instance
        FilterReply reply = filter.decide(model);
        assertThat(reply, is(FilterReply.NEUTRAL));
    }

    /**
     * Edge case: the denied type is a subclass and the supplied model is an
     * instance of that exact subclass. The filter must return {@link FilterReply#DENY}.
     */
    @Test
    public void testDecideDeniesWhenModelIsExactSubclassOfDeniedType() {
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model subModel = new SubModel(); // exact subclass instance
        FilterReply reply = filter.decide(subModel);
        assertThat(reply, is(FilterReply.DENY));
    }

    /**
     * Edge case: passing {@code null} as the model should result in a
     * {@link NullPointerException} because the implementation dereferences
     * {@code model} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        filter.decide(null); // expected to throw NPE
    }

    /**
     * Additional sanity check: using an anonymous subclass of {@link Model}
     * verifies that the filter still treats it as a different concrete class.
     */
    @Test
    public void testDecideNeutralForAnonymousSubclass() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model anonymousModel = new Model() {
            // anonymous subclass – no extra state
        };
        FilterReply reply = filter.decide(anonymousModel);
        assertThat(reply, is(FilterReply.NEUTRAL));
    }
}
