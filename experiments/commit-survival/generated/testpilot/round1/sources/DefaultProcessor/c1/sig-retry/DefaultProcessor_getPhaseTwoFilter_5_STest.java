package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultProcessor_getPhaseTwoFilter_5_STest {

    @Test
    public void testGetPhaseTwoFilter() {
        // -----------------------------------------------------------------
        // Arrange – create a DefaultProcessor with the required constructor
        // arguments (Context and ModelInterpretationContext) so that it can
        // operate without throwing NPEs.
        // -----------------------------------------------------------------
        Context ctx = new ContextBase();
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(ctx, mic);

        // -----------------------------------------------------------------
        // Act – obtain the phase‑two filter.
        // -----------------------------------------------------------------
        ChainedModelFilter phaseTwoFilter = processor.getPhaseTwoFilter();

        // -----------------------------------------------------------------
        // Assert – the filter must be non‑null and must be a ModelFilter.
        // -----------------------------------------------------------------
        assertNotNull("Phase‑two filter should not be null", phaseTwoFilter);

        // -----------------------------------------------------------------
        // 1) The filter should ACCEPT a NamedComponentModel that has a name.
        // -----------------------------------------------------------------
        NamedComponentModel namedModel = new NamedComponentModel();
        namedModel.setName("myComponent");
        FilterReply replyForNamed = phaseTwoFilter.decide(namedModel);
        assertEquals("NamedComponentModel with a name should be ACCEPTED",
                FilterReply.ACCEPT, replyForNamed);

        // -----------------------------------------------------------------
        // 2) For a generic Model (mocked) the filter must NOT return ACCEPT.
        //    The exact value is implementation‑dependent (NEUTRAL or DENY),
        //    but it must differ from ACCEPT.
        // -----------------------------------------------------------------
        Model genericModel = Mockito.mock(Model.class);
        FilterReply replyForGeneric = phaseTwoFilter.decide(genericModel);
        assertThat("Generic Model should not be ACCEPTED",
                replyForGeneric, not(equalTo(FilterReply.ACCEPT)));
    }
}
