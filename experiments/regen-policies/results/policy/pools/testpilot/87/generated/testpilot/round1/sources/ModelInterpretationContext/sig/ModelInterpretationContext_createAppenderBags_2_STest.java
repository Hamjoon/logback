package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ModelInterpretationContext_createAppenderBags_2_STest {

    @Test
    public void testCreateAppenderBags() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.setContext(mockContext);

        // Act: invoke the method under test
        mic.createAppenderBags();

        // Assert: the private fields that hold the bags must be non‑null,
        // be instances of AppenderAttachableImpl and be distinct objects.
        java.lang.reflect.Field bagField = ModelInterpretationContext.class
                .getDeclaredField("appenderBag");
        bagField.setAccessible(true);
        Object appenderBag = bagField.get(mic);

        java.lang.reflect.Field attachableField = ModelInterpretationContext.class
                .getDeclaredField("appenderAttachableBag");
        attachableField.setAccessible(true);
        Object appenderAttachableBag = attachableField.get(mic);

        assertNotNull("appenderBag should be created", appenderBag);
        assertNotNull("appenderAttachableBag should be created", appenderAttachableBag);

        assertThat(appenderBag,
                Matchers.instanceOf(ch.qos.logback.core.spi.AppenderAttachableImpl.class));
        assertThat(appenderAttachableBag,
                Matchers.instanceOf(ch.qos.logback.core.spi.AppenderAttachableImpl.class));

        assertNotSame("The two bags must be distinct instances",
                appenderBag, appenderAttachableBag);
    }
}
