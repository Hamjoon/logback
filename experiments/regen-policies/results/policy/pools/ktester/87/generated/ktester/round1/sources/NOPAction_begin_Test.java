package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class NOPAction_begin_Test {

    private NOPAction action;

    private SaxEventInterpretationContext ec;

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // Build the interpretation context with the mocked dependencies.
        ec = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Create the action under test.
        action = new NOPAction();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Verify that the NOPAction truly performed no interactions.
        verifyNoInteractions(mockContext, mockInterpreter, mockAttributes);
        // Close the Mockito open mocks to avoid memory leaks.
        mocks.close();
    }

    @Test
    void beginDoesNothing() {
        assertDoesNotThrow(() -> action.begin(ec, "testElement", mockAttributes));
        // No further verification needed – the @AfterEach check already ensures
        // that the mocked collaborators were not touched.
    }

    @Test
    void endDoesNothing() {
        assertDoesNotThrow(() -> action.end(ec, "testElement"));
        // Again, the @AfterEach verification guarantees no side‑effects.
    }
}
