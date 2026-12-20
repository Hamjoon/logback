package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class ElseAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the objects required by the method
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        ElseAction elseAction = new ElseAction();

        // Act: invoke the protected method (accessible because the test class is in the same package)
        Model result = elseAction.buildCurrentModel(mockContext, "else", mockAttributes);

        // Assert: the method should return a non‑null ElseModel instance
        assertNotNull("Returned model should not be null", result);
        assertThat("Returned model should be an ElseModel", result, instanceOf(ElseModel.class));
    }
}
