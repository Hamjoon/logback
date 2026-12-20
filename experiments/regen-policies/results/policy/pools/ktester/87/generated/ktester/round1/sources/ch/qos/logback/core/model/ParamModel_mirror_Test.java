package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.lang.reflect.InvocationTargetException;

@ExtendWith(MockitoExtension.class)
class ParamModel_mirror_Test {

    /**
     * Data holder for exception test cases.
     */
    private static class ExceptionCase {

        final Model modelArgument;

        final Class<? extends Throwable> expectedException;

        final String description;

        ExceptionCase(Model modelArgument, Class<? extends Throwable> expectedException, String description) {
            this.modelArgument = modelArgument;
            this.expectedException = expectedException;
            this.description = description;
        }

        @Override
        public String toString() {
            // JUnit displays this in the test name, making the report readable.
            return description;
        }
    }

    /**
     * Helper that invokes the protected {@code mirror} method via reflection.
     *
     * @param target the instance on which {@code mirror} is invoked
     * @param source the {@link Model} argument passed to {@code mirror}
     */
    private void invokeMirror(ParamModel target, Model source) throws Exception {
        Method mirrorMethod = ParamModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        try {
            mirrorMethod.invoke(target, source);
        } catch (InvocationTargetException ite) {
            // Unwrap the exception thrown by the invoked method so that the test
            // sees the original cause (e.g., NullPointerException or ClassCastException)
            Throwable cause = ite.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            } else if (cause instanceof Error) {
                throw (Error) cause;
            } else {
                // Should never happen, but wrap just in case
                throw new RuntimeException(cause);
            }
        }
    }

    /**
     * Supplies the exception scenarios defined in the JSON test case description.
     *
     * @return a stream of {@link ExceptionCase} instances.
     */
    private static Stream<ExceptionCase> exceptionCasesProvider() {
        // Case 1: null argument – should result in NullPointerException.
        ExceptionCase nullCase = new ExceptionCase(null, NullPointerException.class, "mirror(null) should throw NullPointerException");
        // Case 2: a Model implementation that is NOT a ParamModel – should result in ClassCastException.
        Model nonParamModel = new Model() {
        };
        ExceptionCase classCastCase = new ExceptionCase(nonParamModel, ClassCastException.class, "mirror(non‑ParamModel) should throw ClassCastException");
        return Stream.of(nullCase, classCastCase);
    }

    @Test
    void mirror_copiesValueFromSource() throws Exception {
        // given: a source ParamModel with a specific value
        ParamModel source = new ParamModel();
        source.setValue("sourceValue");
        // and: a target ParamModel with a different initial value
        ParamModel target = new ParamModel();
        target.setValue("initialTargetValue");
        // when: mirror is invoked
        invokeMirror(target, source);
        // then: the target's value must be overwritten by the source's value
        assertEquals("sourceValue", target.getValue(), "Target's value should be overwritten by source's value after mirroring");
    }

    @Test
    void mirror_throwsClassCastExceptionWhenModelIsNotParamModel() {
        // given
        ParamModel target = new ParamModel();
        // A dummy Model implementation that is NOT a ParamModel.
        Model nonParamModel = new Model() {
        };
        // when / then
        Exception exception = assertThrows(ClassCastException.class, () -> {
            invokeMirror(target, nonParamModel);
        });
        // optional: verify exception message contains the expected class name
        assertTrue(exception.getMessage().contains("ParamModel"), "Exception message should indicate a cast to ParamModel failed");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("exceptionCasesProvider")
    void mirror_exception_cases(ExceptionCase testCase) {
        // given
        ParamModel target = new ParamModel();
        // when / then
        Throwable thrown = assertThrows(testCase.expectedException, () -> {
            invokeMirror(target, testCase.modelArgument);
        }, testCase.description);
        // Additional sanity check for ClassCastException message (optional but helpful)
        if (thrown instanceof ClassCastException) {
            assertTrue(thrown.getMessage().contains("ParamModel"), "Exception message should indicate a cast to ParamModel failed");
        }
    }
}
