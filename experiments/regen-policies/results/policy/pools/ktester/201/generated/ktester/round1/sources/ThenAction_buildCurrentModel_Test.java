package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.xml.sax.helpers.AttributesImpl;

@ExtendWith(MockitoExtension.class)
class ThenAction_buildCurrentModel_Test {

    // -----------------------------------------------------------------------
    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    private SaxEventInterpretationContext interpretationContext;

    private ThenAction thenAction;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the Mockito annotations (handled automatically by the
        // MockitoExtension, but kept for clarity if additional manual stubbing
        // is required later).
        MockitoAnnotations.openMocks(this);
        // Build a fresh interpretation context that the focal method expects.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // The class under test – ThenAction does not require any constructor
        // arguments, it can be instantiated directly.
        thenAction = new ThenAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        reset(mockContext, mockInterpreter, mockAttributes);
    }

    // -----------------------------------------------------------------------
    @Test
    void buildCurrentModel_returnsThenModelInstance() {
        // GIVEN – the parameters are prepared in the @BeforeEach method.
        // WHEN
        Model result = thenAction.buildCurrentModel(interpretationContext, "anyName", mockAttributes);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof ThenModel, "The returned model should be an instance of ThenModel");
    }

    @Test
    void buildCurrentModel_doesNotInteractWithSuppliedParameters() {
        // GIVEN – mocks are clean (no interactions yet).
        // WHEN
        thenAction.buildCurrentModel(interpretationContext, "someName", mockAttributes);
        // THEN – verify that the method does not call any method on the supplied
        // mocks. This ensures the implementation truly ignores its arguments.
        verifyNoInteractions(mockContext, mockInterpreter, mockAttributes);
    }

    /**
     * Verify that the method always returns a non‑null {@link ThenModel}
     * instance when called with ordinary (non‑null) arguments.
     */
    @Test
    void testBuildCurrentModelReturnsThenModel() {
        // GIVEN – a valid name and a real Attributes implementation.
        String name = "then";
        Attributes attributes = new AttributesImpl();
        // WHEN
        Model result = thenAction.buildCurrentModel(interpretationContext, name, attributes);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof ThenModel, "The returned model should be an instance of ThenModel");
    }

    /**
     * Ensure that the method does not interact with any of the supplied
     * parameters. This confirms the implementation truly ignores its arguments.
     */
    @Test
    void testBuildCurrentModelIgnoresParameters() {
        // GIVEN – mocks are clean (no interactions yet).
        // WHEN
        thenAction.buildCurrentModel(interpretationContext, "differentName", mockAttributes);
        // THEN – verify that the method does not call any method on the supplied
        // mocks. This ensures the implementation truly ignores its arguments.
        verifyNoInteractions(mockContext, mockInterpreter, mockAttributes);
    }

    /**
     * The method should be robust against {@code null} values for all its
     * parameters and still return a fresh {@link ThenModel}.
     */
    @Test
    void testBuildCurrentModelHandlesNullParameters() {
        // GIVEN – all arguments are null.
        SaxEventInterpretationContext nullContext = null;
        String nullName = null;
        Attributes nullAttributes = null;
        // WHEN
        Model result = thenAction.buildCurrentModel(nullContext, nullName, nullAttributes);
        // THEN
        assertNotNull(result, "Even with null arguments the method must return a non‑null model");
        assertTrue(result instanceof ThenModel, "The returned object must be a ThenModel instance");
    }

    /**
     * Each invocation must create a brand‑new {@link ThenModel} rather than
     * reusing a previously created instance.
     */
    @Test
    void testBuildCurrentModelCreatesNewInstanceEachCall() {
        // GIVEN – two separate calls.
        Model first = thenAction.buildCurrentModel(interpretationContext, "then", new AttributesImpl());
        Model second = thenAction.buildCurrentModel(interpretationContext, "then", new AttributesImpl());
        // THEN – the two results must be distinct objects.
        assertNotSame(first, second, "Two consecutive calls should return distinct ThenModel instances");
    }

    /**
     * Confirm that the returned object conforms to the expected type hierarchy:
     * it must be a {@link ThenModel} and also implement the {@link Model} interface.
     */
    @Test
    void testBuildCurrentModelImplementsModelInterface() {
        // GIVEN – a normal call.
        Model result = thenAction.buildCurrentModel(interpretationContext, "then", new AttributesImpl());
        // THEN
        assertTrue(result instanceof ThenModel, "Result should be an instance of ThenModel");
        assertTrue(result instanceof Model, "Result should also implement the Model interface");
    }
}
