package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class DependencyDefinitionTest {

    /* -------------------------------------------------------------
       Basic happy‑path tests
       ------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetters_basicValues() {
        Model model = new Model();
        model.setTag("testModel");
        String dependee = "someDep";

        DependencyDefinition dd = new DependencyDefinition(model, dependee);

        // the same Model instance must be returned
        assertSame("Depender should be the same instance passed to the constructor",
                model, dd.getDepender());

        // the dependee string must be returned unchanged
        assertEquals("Dependee string should be returned unchanged",
                dependee, dd.getDependee());
    }

    /* -------------------------------------------------------------
       Edge‑case: null arguments
       ------------------------------------------------------------- */

    @Test
    public void testConstructor_nullDepender() {
        String dependee = "onlyDependee";

        DependencyDefinition dd = new DependencyDefinition(null, dependee);

        assertNull("Depender should be null when null is passed to constructor", dd.getDepender());
        assertEquals("Dependee should be stored even when depender is null",
                dependee, dd.getDependee());
    }

    @Test
    public void testConstructor_nullDependee() {
        Model model = new Model();

        DependencyDefinition dd = new DependencyDefinition(model, null);

        assertSame("Depender should be the same instance even when dependee is null",
                model, dd.getDepender());
        assertNull("Dependee should be null when null is passed to constructor", dd.getDependee());
    }

    @Test
    public void testConstructor_bothNull() {
        DependencyDefinition dd = new DependencyDefinition(null, null);

        assertNull("Depender should be null", dd.getDepender());
        assertNull("Dependee should be null", dd.getDependee());
    }

    /* -------------------------------------------------------------
       Edge‑case: empty / whitespace strings
       ------------------------------------------------------------- */

    @Test
    public void testConstructor_emptyDependee() {
        Model model = new Model();
        DependencyDefinition dd = new DependencyDefinition(model, "");

        assertSame(model, dd.getDepender());
        assertEquals("", dd.getDependee());
    }

    @Test
    public void testConstructor_whitespaceDependee() {
        Model model = new Model();
        String ws = "   ";
        DependencyDefinition dd = new DependencyDefinition(model, ws);

        assertSame(model, dd.getDepender());
        assertEquals(ws, dd.getDependee());
    }

    /* -------------------------------------------------------------
       Mutability check – the getter returns the original Model reference
       ------------------------------------------------------------- */

    @Test
    public void testDependerReferenceIsLive() {
        Model model = new Model();
        model.setTag("original");
        DependencyDefinition dd = new DependencyDefinition(model, "dep");

        // Change the Model after the DependencyDefinition has been created
        model.setTag("modified");

        // The getter must reflect the modification because it returns the same object
        assertSame("Getter must return the same Model instance", model, dd.getDepender());
        assertEquals("modified", dd.getDepender().getTag());
    }

    /* -------------------------------------------------------------
       No‑exception guarantee – constructor should never throw for
       allowed inputs (including nulls). This is verified implicitly by
       the tests above, but we add an explicit sanity test.
       ------------------------------------------------------------- */

    @Test
    public void testConstructorNeverThrows() {
        try {
            new DependencyDefinition(null, null);
            new DependencyDefinition(new Model(), null);
            new DependencyDefinition(null, "any");
            new DependencyDefinition(new Model(), "any");
        } catch (Exception e) {
            fail("Constructor should not throw any exception, but threw: " + e);
        }
    }
}
