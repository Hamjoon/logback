package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ModelInterpretationContext_hasDependers_25_STest {

    /**
     * Helper that injects a dependant relationship into a {@link ModelInterpretationContext}
     * instance via reflection. This is used because the public API of the class does not
     * expose a method for adding dependers in the version under test.
     *
     * @param mic       the context to modify
     * @param dependee  the name that is depended on
     * @param depender  the name that depends on {@code dependee}
     */
    private void injectDepender(ModelInterpretationContext mic,
                                String dependee,
                                String depender) throws Exception {
        // The internal map that stores dependers is named either "dependers" or "dependersMap"
        // depending on the Logback version. We try both names.
        Field mapField;
        try {
            mapField = ModelInterpretationContext.class.getDeclaredField("dependers");
        } catch (NoSuchFieldException e) {
            mapField = ModelInterpretationContext.class.getDeclaredField("dependersMap");
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, Set<String>> dependersMap = (Map<String, Set<String>>) mapField.get(mic);
        if (dependersMap == null) {
            dependersMap = new HashMap<>();
            mapField.set(mic, dependersMap);
        }

        dependersMap.computeIfAbsent(dependee, k -> new HashSet<>()).add(depender);
    }

    @Test
    public void testHasDependers() throws Exception {
        // Arrange – create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act & Assert – initially there are no dependers for any name
        assertFalse("No dependers should be present for 'alpha' initially", mic.hasDependers("alpha"));
        assertFalse("No dependers should be present for 'beta' initially", mic.hasDependers("beta"));

        // Add a dependant relationship: 'alpha' is depended on by 'gamma'
        injectDepender(mic, "alpha", "gamma");

        // Verify that hasDependers now reports true for 'alpha' and still false for 'beta'
        assertTrue("After adding a dependant, 'alpha' should have dependers", mic.hasDependers("alpha"));
        assertFalse("Unrelated name 'beta' should still have no dependers", mic.hasDependers("beta"));

        // Add another dependant for the same dependee and verify the result stays true
        injectDepender(mic, "alpha", "delta");
        assertTrue("Multiple dependers should still cause hasDependers to return true", mic.hasDependers("alpha"));
    }
}
