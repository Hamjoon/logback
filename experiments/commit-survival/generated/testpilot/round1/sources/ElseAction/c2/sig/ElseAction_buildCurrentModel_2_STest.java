package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ElseAction_buildCurrentModel_2_STest {

    /**
     * A thin wrapper that makes the protected {@code buildCurrentModel} method
     * accessible for testing.
     */
    private static class TestableElseAction extends ElseAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the testable action and mock collaborators
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = mock(Attributes.class);
        String dummyName = "else";

        // Act: invoke the protected method via the wrapper
        Model result = action.invokeBuildCurrentModel(mockContext, dummyName, mockAttributes);

        // Assert: the result must be a non‑null ElseModel instance
        assertNotNull("The returned model should not be null", result);
        assertTrue("The returned model should be an instance of ElseModel",
                result instanceof ElseModel);

        // Verify that the method does not interact with the supplied context or attributes
        // (the current implementation of ElseAction does not use them)
        verifyZeroInteractions(mockContext, mockAttributes);
    }
}
