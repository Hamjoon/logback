package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateValueAttribute_Test {

    @Mock
    ContextAware mockOrigin;               // origin passed to the validator

    @Mock
    Context mockContext;                   // context returned by mockOrigin.getContext()

    @Mock
    SaxEventInterpretationContext mockIntercon;

    @Mock
    Attributes mockAttributes;

    // for manual close of MockitoAnnotations if needed
    AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the @Mock fields (MockitoExtension already does this,
        // but we keep a reference to close them explicitly if required).
        mocks = MockitoAnnotations.openMocks(this);
        // stub the ContextAware to return a mock Context – required by the
        // PreconditionValidator constructor (it calls origin.getContext()).
        when(mockOrigin.getContext()).thenReturn(mockContext);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // close the Mockito openMocks to avoid memory leaks.
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    void validateValueAttribute_delegatesToGenericWithCorrectConstant() {
        // GIVEN – a real PreconditionValidator wrapped in a spy so we can
        // verify the interaction with the protected generic method.
        PreconditionValidator realValidator = new PreconditionValidator(mockOrigin, mockIntercon, "someTag", mockAttributes);
        PreconditionValidator spyValidator = spy(realValidator);
        // Stub the generic method to simply return the spy itself.
        // This prevents execution of the real generic logic (which is irrelevant
        // for this unit‑test) and allows us to verify the argument.
        doReturn(spyValidator).when(spyValidator).generic(JoranConstants.VALUE_ATTR);
        // WHEN – the method under test is invoked.
        PreconditionValidator returned = spyValidator.validateValueAttribute();
        // THEN – generic must have been called exactly once with the VALUE_ATTR constant.
        verify(spyValidator, times(1)).generic(JoranConstants.VALUE_ATTR);
        // And the method should return the same validator instance (as per contract).
        assertSame(spyValidator, returned, "validateValueAttribute should return the validator itself");
    }

    /**
     * When {@code generic()} returns a *different* validator instance,
     * {@code validateValueAttribute()} must propagate that instance unchanged.
     */
    @Test
    void validateValueAttribute_returnsDifferentInstanceWhenGenericReturnsNew() {
        // GIVEN
        PreconditionValidator realValidator = new PreconditionValidator(mockOrigin, mockIntercon, "tag", mockAttributes);
        PreconditionValidator spyValidator = spy(realValidator);
        // Create a distinct mock to be returned by generic().
        PreconditionValidator otherValidator = mock(PreconditionValidator.class);
        doReturn(otherValidator).when(spyValidator).generic(JoranConstants.VALUE_ATTR);
        // WHEN
        PreconditionValidator result = spyValidator.validateValueAttribute();
        // THEN
        assertSame(otherValidator, result, "validateValueAttribute should return the instance produced by generic()");
    }

    /**
     * Capture the argument passed to {@code generic()} and assert that it is
     * exactly {@link JoranConstants#VALUE_ATTR}.
     */
    @Test
    void validateValueAttribute_genericReceivesCorrectConstant() {
        // GIVEN
        PreconditionValidator realValidator = new PreconditionValidator(mockOrigin, mockIntercon, "tag", mockAttributes);
        PreconditionValidator spyValidator = spy(realValidator);
        // Use an ArgumentCaptor to capture the argument.
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        doReturn(spyValidator).when(spyValidator).generic(captor.capture());
        // WHEN
        spyValidator.validateValueAttribute();
        // THEN
        assertEquals(JoranConstants.VALUE_ATTR, captor.getValue(),
                "The attribute name passed to generic() must be VALUE_ATTR");
    }

    /**
     * Verify that a {@link RuntimeException} thrown by {@code generic()}
     * propagates unchanged.
     */
    @Test
    void validateValueAttribute_propagatesRuntimeException() {
        // GIVEN
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIntercon, "tag", mockAttributes);
        PreconditionValidator spy = spy(validator);
        RuntimeException toThrow = new IllegalStateException("boom");
        doThrow(toThrow).when(spy).generic(JoranConstants.VALUE_ATTR);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                spy::validateValueAttribute,
                "RuntimeException from generic() must propagate");
        assertSame(toThrow, ex, "The same exception instance should be propagated");
    }

    /**
     * Verify that an {@link Error} (e.g., {@link AssertionError}) thrown by
     * {@code generic()} propagates unchanged.
     */
    @Test
    void validateValueAttribute_propagatesError() {
        // GIVEN
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIntercon, "tag", mockAttributes);
        PreconditionValidator spy = spy(validator);
        AssertionError toThrow = new AssertionError("assertion failed");
        doThrow(toThrow).when(spy).generic(JoranConstants.VALUE_ATTR);
        // WHEN / THEN
        AssertionError err = assertThrows(AssertionError.class,
                spy::validateValueAttribute,
                "Error from generic() must propagate");
        assertSame(toThrow, err, "The same Error instance should be propagated");
    }

    /**
     * Verify that a {@link RuntimeException} wrapping a checked exception
     * (e.g., {@link IOException}) propagates unchanged.
     */
    @Test
    void validateValueAttribute_propagatesRuntimeExceptionWrappingCheckedException() {
        // GIVEN
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIntercon, "tag", mockAttributes);
        PreconditionValidator spy = spy(validator);
        RuntimeException wrapped = new RuntimeException(new IOException("io fail"));
        doThrow(wrapped).when(spy).generic(JoranConstants.VALUE_ATTR);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class,
                spy::validateValueAttribute,
                "Wrapped RuntimeException must propagate");
        assertSame(wrapped, ex, "The same RuntimeException instance should be propagated");
        assertTrue(ex.getCause() instanceof IOException,
                "Cause of the propagated RuntimeException should be the original IOException");
    }

    /**
     * Parameterised test that checks propagation for several exception types.
     * Demonstrates reuse of the same verification logic.
     */
    @ParameterizedTest
    @ValueSource(classes = { IllegalArgumentException.class, NullPointerException.class, AssertionError.class })
    void validateValueAttribute_exceptionPropagation(Class<? extends Throwable> exceptionClass) throws Exception {
        // GIVEN
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIntercon, "tag", mockAttributes);
        PreconditionValidator spy = spy(validator);
        Throwable toThrow = exceptionClass.getDeclaredConstructor(String.class)
                .newInstance("generated for test");
        doThrow(toThrow).when(spy).generic(JoranConstants.VALUE_ATTR);
        // WHEN / THEN
        Throwable thrown = assertThrows(exceptionClass,
                spy::validateValueAttribute,
                "Exception of type " + exceptionClass.getSimpleName() + " must propagate");
        assertSame(toThrow, thrown,
                "The same exception instance should be propagated for " + exceptionClass.getSimpleName());
    }
}