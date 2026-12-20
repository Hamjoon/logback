package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertNotNull;

/**
 * Unit test for {@link ElseAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 *
 * The method is {@code protected}, but because this test resides in the same package
 * it can be invoked directly. The test verifies that the method always returns an
 * {@link ElseModel} instance regardless of the supplied {@link Attributes} or element name.
 */
public class ElseAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the action under test and mock collaborators.
        ElseAction elseAction = new ElseAction();

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Stub a couple of attribute‑related calls to ensure they can be invoked without NPE.
        Mockito.when(mockAttributes.getLength()).thenReturn(1);
        Mockito.when(mockAttributes.getQName(0)).thenReturn("dummy");
        Mockito.when(mockAttributes.getValue(0)).thenReturn("value");

        // Act: invoke the protected method (accessible because we are in the same package).
        Model model = elseAction.buildCurrentModel(mockContext, "else", mockAttributes);

        // Assert: the returned model must be a non‑null ElseModel.
        assertNotNull("The model should not be null", model);
        assertThat("The model should be an instance of ElseModel", model, instanceOf(ElseModel.class));
    }
}
