package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.spi.BeanDescriptionCache;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link ImplicitModelHandler#getSupportedModelClass()}.
 *
 * <p>The original test failed because {@link ImplicitModelHandler} does not have a
 * no‑arg constructor – it requires a {@link Context} and a
 * {@link BeanDescriptionCache}.  The fix creates mock instances of those
 * dependencies (using Mockito) and passes them to the constructor of an
 * anonymous concrete subclass.</p>
 */
public class ImplicitModelHandler_getSupportedModelClass_1_SBTest {

    /**
     * Verifies that {@link ImplicitModelHandler#getSupportedModelClass()}
     * returns {@link ImplicitModel}. The method is {@code protected}, so we
     * instantiate an anonymous subclass to gain access.
     */
    @Test
    public void testGetSupportedModelClass() {
        // Create mock dependencies required by the constructor.
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);

        // Instantiate an anonymous concrete subclass of the (possibly abstract) handler.
        ImplicitModelHandler handler = new ImplicitModelHandler(mockContext, mockCache) {
            // No additional behaviour required.
        };

        // Invoke the protected method via the subclass instance.
        Class<? extends ImplicitModel> result = handler.getSupportedModelClass();

        // The contract states that the returned class must be ImplicitModel.class.
        assertEquals("The supported model class should be ImplicitModel.class",
                     ImplicitModel.class, result);
    }
}
