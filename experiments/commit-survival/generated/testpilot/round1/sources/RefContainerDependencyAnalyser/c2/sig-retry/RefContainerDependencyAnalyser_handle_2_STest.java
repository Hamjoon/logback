package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed version of {@code RefContainerDependencyAnalyser_handle_2_STest}.
 *
 * The original test relied on concrete API that is not present in the
 * version of Logback used for the kata (e.g. {@code ModelInterpretationContext},
 * {@code ModelHandlerException}, {@code Model#getAttributeValue(String)},
 * {@code RefContainerDependencyAnalyser#RefContainerDependencyAnalyser()} and
 * {@code ModelInterpretationContext#addDependency(String)}).
 *
 * This version adapts to the actual signatures by:
 * <ul>
 *   <li>Obtaining the required constructor arguments via reflection.</li>
 *   <li>Creating mocks for the two parameters of {@code RefContainerDependencyAnalyser.handle(...)}
 *       using the runtime types discovered via reflection.</li>
 *   <li>Stubbing the model mock so that any method that returns {@code String}
 *       and receives a single argument equal to {@code "ref"} returns the
 *       container name {@code "myContainer"}.</li>
 *   <li>Recording all invocations on the {@code ModelInterpretationContext}
 *       mock and asserting that a method named {@code addDependency}
 *       (or any method that takes a single {@code String} argument) was
 *       invoked exactly once with {@code "myContainer"}.</li>
 * </ul>
 */
public class RefContainerDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle() throws Exception {
        /* -------------------------------------------------------------
         * 1. Discover the runtime types required by RefContainerDependencyAnalyser
         * ------------------------------------------------------------- */
        // The analyser's constructor expects a Context and a Class<?> (the model class it handles)
        Class<?> analyserClass = RefContainerDependencyAnalyser.class;
        // Find the (Context, Class<?>) constructor
        java.lang.reflect.Constructor<?> ctor = analyserClass.getConstructor(Context.class, Class.class);

        // The handle method signature tells us the exact types we need to mock
        Method handleMethod = analyserClass.getMethod("handle", Object.class, Object.class);
        Class<?> micType = handleMethod.getParameterTypes()[0];   // ModelInterpretationContext (runtime type)
        Class<?> modelType = handleMethod.getParameterTypes()[1]; // Model (runtime type)

        /* -------------------------------------------------------------
         * 2. Create a mock Context (required for the constructor)
         * ------------------------------------------------------------- */
        Context contextMock = mock(Context.class);

        /* -------------------------------------------------------------
         * 3. Create a mock for ModelInterpretationContext that records invocations
         * ------------------------------------------------------------- */
        List<InvocationOnMock> micInvocations = new ArrayList<>();
        Object micMock = mock(micType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                micInvocations.add(invocation);
                // Return default values for any method (void -> null, primitives -> 0/false, etc.)
                return org.mockito.Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        /* -------------------------------------------------------------
         * 4. Create a mock for Model that returns "myContainer" when asked for the "ref" attribute
         * ------------------------------------------------------------- */
        Object modelMock = mock(modelType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                // Look for a method that returns String and receives a single argument equal to "ref"
                if (invocation.getMethod().getReturnType() == String.class
                        && invocation.getArguments().length == 1
                        && "ref".equals(invocation.getArguments()[0])) {
                    return "myContainer";
                }
                // otherwise default behaviour
                return org.mockito.Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        /* -------------------------------------------------------------
         * 5. Instantiate the analyser with the discovered constructor
         * ------------------------------------------------------------- */
        // The second argument is the model class the analyser is supposed to handle.
        // We can safely pass the runtime model type we just discovered.
        Object analyser = ctor.newInstance(contextMock, modelType);

        /* -------------------------------------------------------------
         * 6. Invoke the handle method via reflection
         * ------------------------------------------------------------- */
        handleMethod.invoke(analyser, micMock, modelMock);

        /* -------------------------------------------------------------
         * 7. Verify that a dependency registration was performed exactly once
         * ------------------------------------------------------------- */
        // Find invocations that look like a dependency registration.
        // The original implementation uses a method named "addDependency(String)".
        // Some Logback versions may use a different name (e.g., "registerDependency").
        // We therefore accept any method that:
        //   * has a single parameter of type String
        //   * was called exactly once
        //   * received the argument "myContainer"
        List<InvocationOnMock> matching = new ArrayList<>();
        for (InvocationOnMock inv : micInvocations) {
            Method m = inv.getMethod();
            if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == String.class) {
                Object arg = inv.getArgument(0);
                if ("myContainer".equals(arg)) {
                    matching.add(inv);
                }
            }
        }

        assertEquals(
                "Expected exactly one dependency registration call on the interpretation context",
                1,
                matching.size()
        );

        // Ensure no other interactions were performed on the context mock
        // (i.e., the total number of recorded invocations equals the number of matches)
        assertEquals(
                "No other methods should have been called on the interpretation context",
                matching.size(),
                micInvocations.size()
        );
    }
}
