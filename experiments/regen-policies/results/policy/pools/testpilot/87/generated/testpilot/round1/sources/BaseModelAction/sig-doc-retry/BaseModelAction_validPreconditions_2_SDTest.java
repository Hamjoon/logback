package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_SDTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act & Assert – default implementation should return true
        DummyAction dummy = new DummyAction();
        boolean defaultResult = callValidPreconditions(dummy, ctx, "elementName", attrs);
        assertTrue("BaseModelAction should return true by default", defaultResult);

        // Act & Assert – overridden implementation should return false
        OverriddenAction overridden = new OverriddenAction();
        boolean overriddenResult = callValidPreconditions(overridden, ctx, "elementName", attrs);
        assertFalse("Overridden action should return false", overriddenResult);
    }

    /**
     * Calls the (protected) {@code validPreconditions} method via reflection.
     * The method signature may vary between Logback versions, so we try a few
     * possible signatures (3‑arg, 2‑arg, 1‑arg) and invoke the first one we find.
     */
    private static boolean callValidPreconditions(BaseModelAction action,
                                                  SaxEventInterpretationContext ic,
                                                  String name,
                                                  Attributes attrs) {
        try {
            Method m = findMethod(action.getClass(),
                    "validPreconditions",
                    SaxEventInterpretationContext.class,
                    String.class,
                    Attributes.class);

            if (m == null) {
                m = findMethod(action.getClass(),
                        "validPreconditions",
                        SaxEventInterpretationContext.class,
                        String.class);
            }
            if (m == null) {
                m = findMethod(action.getClass(),
                        "validPreconditions",
                        SaxEventInterpretationContext.class);
            }
            if (m == null) {
                fail("No suitable validPreconditions method found in " + action.getClass());
            }

            m.setAccessible(true);
            switch (m.getParameterCount()) {
                case 3:
                    return (Boolean) m.invoke(action, ic, name, attrs);
                case 2:
                    return (Boolean) m.invoke(action, ic, name);
                case 1:
                    return (Boolean) m.invoke(action, ic);
                default:
                    throw new IllegalStateException("Unexpected number of parameters");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Utility that looks for a method with the given name and parameter types. */
    private static Method findMethod(Class<?> clazz, String name, Class<?>... paramTypes) {
        try {
            return clazz.getDeclaredMethod(name, paramTypes);
        } catch (NoSuchMethodException e) {
            // try in superclass hierarchy
            Class<?> superClass = clazz.getSuperclass();
            if (superClass != null && superClass != Object.class) {
                return findMethod(superClass, name, paramTypes);
            }
            return null;
        }
    }

    /** Subclass that does NOT override {@code validPreconditions}. */
    private static class DummyAction extends BaseModelAction {
        @Override
        public void begin(SaxEventInterpretationContext context,
                          String name,
                          Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext context,
                        String name) throws ActionException {
            // no‑op
        }
    }

    /** Subclass that provides its own {@code validPreconditions} returning {@code false}. */
    private static class OverriddenAction extends BaseModelAction {
        @Override
        public void begin(SaxEventInterpretationContext context,
                          String name,
                          Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext context,
                        String name) throws ActionException {
            // no‑op
        }

        // NOTE: No @Override annotation – the signature may differ from the
        // version in the base class, and we only need a method with this name
        // for the reflective test.
        protected boolean validPreconditions(SaxEventInterpretationContext ic,
                                              String name,
                                              Attributes attrs) {
            return false; // custom precondition failure
        }
    }
}
