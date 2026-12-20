package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#peekModel()}.
 */
public class SaxEventInterpretationContext_peekModel_2_SDTest {

    @Test
    public void testPeekModel() {
        // Arrange: create a mock Context and PropertyContainer required by the constructor
        Context mockContext = Mockito.mock(Context.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);

        // Create the interpretation context under test
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockPropertyContainer);

        // Initially the model stack is empty, so peekModel should return null
        assertThat("peekModel should be null when stack is empty", ic.peekModel(), nullValue());

        // Act: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Assert: peekModel should now return the model we just pushed
        assertThat("peekModel should return the top model after push", ic.peekModel(), sameInstance(mockModel));

        // Clean‑up: pop the model and verify the stack is empty again
        ic.popModel();
        assertThat("peekModel should be null after popping the only model", ic.peekModel(), nullValue());
    }
}
