package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class DependencyDefinitionTest {

    /**
     * Public methods extracted from DependencyDefinition:
     *  - DependencyDefinition(Model depender, String dependee)
     *  - String getDependee()
     *  - Model getDepender()
     */

    @Test
    public void testConstructorAndGetters_normalValues() {
        Model model = new Model();
        String dependee = "myDependee";

        DependencyDefinition dd = new DependencyDefinition(model, dependee);

        // verify that the constructor stored the exact references/values
        assertSame("Getter should return the same Model instance passed to the constructor",
                model, dd.getDepender());
        assertEquals("Getter should return the same dependee string passed to the constructor",
                dependee, dd.getDependee());
    }

    @Test
    public void testConstructorWithNullDepender() {
        String dependee = "onlyDependee";

        DependencyDefinition dd = new DependencyDefinition(null, dependee);

        assertNull("Depender should be null when null is passed to the constructor", dd.getDepender());
        assertEquals("Dependee should be returned correctly even when depender is null",
                dependee, dd.getDependee());
    }

    @Test
    public void testConstructorWithNullDependee() {
        Model model = new Model();

        DependencyDefinition dd = new DependencyDefinition(model, null);

        assertSame("Depender should be returned correctly even when dependee is null", model, dd.getDepender());
        assertNull("Dependee should be null when null is passed to the constructor", dd.getDependee());
    }

    @Test
    public void testConstructorWithBothNull() {
        DependencyDefinition dd = new DependencyDefinition(null, null);

        assertNull("Depender should be null when both arguments are null", dd.getDepender());
        assertNull("Dependee should be null when both arguments are null", dd.getDependee());
    }

    @Test
    public void testDependerReferenceIsLive() {
        Model model = new Model();
        model.setTag("initialTag");

        DependencyDefinition dd = new DependencyDefinition(model, "dep");

        // Change the Model after the DependencyDefinition has been created
        model.setTag("updatedTag");

        // The getter should reflect the updated state because the same instance is stored
        assertEquals("Getter should reflect changes made to the original Model instance",
                "updatedTag", dd.getDepender().getTag());
    }

    @Test
    public void testDependeeImmutableReference() {
        String original = new String("original"); // new instance to ensure distinct object
        DependencyDefinition dd = new DependencyDefinition(new Model(), original);

        // Attempt to modify the original string reference (strings are immutable, so we replace the variable)
        original = "changed";

        // The DependencyDefinition should still hold the original string value
        assertEquals("Getter should return the original dependee string, not the reassigned variable",
                "original", dd.getDependee());
    }
}
