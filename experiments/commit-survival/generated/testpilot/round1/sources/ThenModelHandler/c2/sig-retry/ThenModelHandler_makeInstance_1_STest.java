package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ThenModelHandler_makeInstance_1_STest {

    /**
     * Helper that creates a mock {@link ModelInterpretationContext} which returns the
     * supplied {@code branchState} when its {@code getIfModelBranchState()} method is
     * invoked. The mock is created with a generic {@link org.mockito.stubbing.Answer}
     * so we do not need to reference the method directly at compile time.
     */
    private ModelInterpretationContext mockContextWithBranchState(final Object branchState) {
        return Mockito.mock(ModelInterpretationContext.class, invocation -> {
            if ("getIfModelBranchState".equals(invocation.getMethod().getName())) {
                return branchState;
            }
            // default behaviour for any other method
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange – create a mock Context (no behaviour needed)
        Context mockContext = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // 1) Happy path – the interpretation context is in the THEN branch.
        // -----------------------------------------------------------------
        // Obtain the enum constant for the THEN branch via reflection to avoid
        // compile‑time coupling to the exact constant name.
        Class<?> branchStateClass = IfModel.BranchState.class;
        Object thenState = Enum.valueOf((Class<Enum>) branchStateClass, "THEN");

        ModelInterpretationContext icThen = mockContextWithBranchState(thenState);
        ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, icThen);
        assertNotNull("Handler should not be null when branch state is THEN", handler);
        assertTrue("Handler should be an instance of ThenModelHandler",
                handler instanceof ThenModelHandler);

        // -----------------------------------------------------------------
        // 2) Error path – the interpretation context is NOT in the THEN branch.
        // -----------------------------------------------------------------
        // Obtain the enum constant for the ELSE branch (again via reflection).
        Object elseState = Enum.valueOf((Class<Enum>) branchStateClass, "ELSE");

        ModelInterpretationContext icElse = mockContextWithBranchState(elseState);
        try {
            ThenModelHandler.makeInstance(mockContext, icElse);
            fail("Expected ModelHandlerException when branch state is not THEN");
        } catch (ModelHandlerException e) {
            // The exact error code may vary between Logback versions; we only
            // verify that an exception of the expected type is thrown.
            assertNotNull("Exception should contain a message", e.getMessage());
        }
    }
}
