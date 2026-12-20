package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AllowAllModelFilter_decide_1_SBTest {

    @Test
    public void testDecide() {
        // Arrange
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model mockModel = Mockito.mock(Model.class);

        // Act
        FilterReply result = filter.decide(mockModel);

        // Assert
        assertEquals(FilterReply.ACCEPT, result);
        // The filter should not interact with the model at all.
        Mockito.verifyNoInteractions(mockModel);
    }
}
