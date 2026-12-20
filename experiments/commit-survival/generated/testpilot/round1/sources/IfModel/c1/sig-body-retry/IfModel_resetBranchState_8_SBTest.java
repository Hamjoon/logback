package ch.qos.logback.core.model.conditional;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.nullValue;

public class IfModel_resetBranchState_8_SBTest {

    @Test
    public void testResetBranchState() throws Exception {
        // Arrange: create an IfModel instance and force a non‑null branchState
        IfModel ifModel = new IfModel();

        // The field that stores the branch state is an inner class named BranchState.
        // We need to create a proper instance of that inner class (it may be a non‑static
        // inner class, therefore its constructor expects the outer IfModel instance).
        Class<?> branchStateClass = Class.forName(
                "ch.qos.logback.core.model.conditional.IfModel$BranchState");

        Constructor<?> ctor = branchStateClass.getDeclaredConstructor(IfModel.class);
        ctor.setAccessible(true);
        Object dummyBranchState = ctor.newInstance(ifModel);

        // Use reflection to set the private field to the dummy instance.
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        branchStateField.set(ifModel, dummyBranchState);

        // Act: invoke the method under test
        ifModel.resetBranchState();

        // Assert: the branchState field should have been cleared (set to null)
        assertThat(branchStateField.get(ifModel), nullValue());
    }
}
