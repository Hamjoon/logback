package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModel_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Create two instances with identical state
        Object component = new Object();

        NamedComponentModel modelA = new NamedComponentModel();
        modelA.setName("myName");
        modelA.setComponent(component);

        NamedComponentModel modelB = new NamedComponentModel();
        modelB.setName("myName");
        modelB.setComponent(component);

        // hashCode must be consistent on repeated invocations
        int hashA1 = modelA.hashCode();
        int hashA2 = modelA.hashCode();
        assertEquals("hashCode should be stable across calls", hashA1, hashA2);

        // Equal state should yield equal hash codes
        assertEquals("Identical models must have identical hash codes",
                modelA.hashCode(), modelB.hashCode());

        // Different name should change the hash code
        NamedComponentModel modelDiffName = new NamedComponentModel();
        modelDiffName.setName("otherName");
        modelDiffName.setComponent(component);
        assertThat("Different name should produce a different hash code",
                modelDiffName.hashCode(), not(equalTo(modelA.hashCode())));

        // Different component should change the hash code
        NamedComponentModel modelDiffComponent = new NamedComponentModel();
        modelDiffComponent.setName("myName");
        modelDiffComponent.setComponent(new Object());
        assertThat("Different component should produce a different hash code",
                modelDiffComponent.hashCode(), not(equalTo(modelA.hashCode())));
    }
}
