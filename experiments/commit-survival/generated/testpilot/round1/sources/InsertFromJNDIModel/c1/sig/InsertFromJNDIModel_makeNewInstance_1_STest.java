package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Test for the protected {@code makeNewInstance()} method of {@link InsertFromJNDIModel}.
 * The method is accessed via a small test‑specific subclass that exposes it as a public method.
 */
public class InsertFromJNDIModel_makeNewInstance_1_STest {

    /** Simple subclass that makes the protected method accessible for testing. */
    static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        /** Calls the protected {@code makeNewInstance()} of the super class. */
        public InsertFromJNDIModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange – create an instance of the testable subclass.
        TestableInsertFromJNDIModel original = new TestableInsertFromJNDIModel();

        // Act – invoke the protected method via the public wrapper.
        InsertFromJNDIModel newInstance = original.invokeMakeNewInstance();

        // Assert – the method should return a non‑null, distinct instance of the correct type.
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a new instance, not the original", original, newInstance);
        assertThat("Returned object should be an InsertFromJNDIModel", newInstance,
                Matchers.instanceOf(InsertFromJNDIModel.class));
    }
}
