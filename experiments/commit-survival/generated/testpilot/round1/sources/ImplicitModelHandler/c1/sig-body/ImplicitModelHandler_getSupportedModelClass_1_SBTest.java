package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModelHandler_getSupportedModelClass_1_SBTest {

    /**
     * Verifies that {@link ImplicitModelHandler#getSupportedModelClass()}
     * returns {@link ImplicitModel}. The method is {@code protected}, so we
     * instantiate an anonymous subclass to gain access.
     */
    @Test
    public void testGetSupportedModelClass() {
        // Create an anonymous concrete subclass of the (possibly abstract) handler.
        ImplicitModelHandler handler = new ImplicitModelHandler() {
            // No additional behaviour required.
        };

        // Invoke the protected method via the subclass instance.
        Class<? extends ImplicitModel> result = handler.getSupportedModelClass();

        // The contract states that the returned class must be ImplicitModel.class.
        assertEquals("The supported model class should be ImplicitModel.class",
                     ImplicitModel.class, result);
    }
}
