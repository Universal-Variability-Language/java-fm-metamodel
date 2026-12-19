package de.vill.parsing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import de.vill.main.UVLModelFactory;
import de.vill.model.Feature;
import de.vill.model.FeatureModel;
import de.vill.model.constraint.Constraint;
import de.vill.model.constraint.ExpressionConstraint;

public class RoundingAndLengthParsingTest {

    private FeatureModel parseModel(String model) {
        return new UVLModelFactory().parse(model);
    }

    private void assertConstraintEvaluates(FeatureModel fm, String featureName, double expected) {
        assertEquals(1, fm.getOwnConstraints().size());
        Constraint constraint = fm.getOwnConstraints().get(0);
        assertTrue(constraint instanceof ExpressionConstraint);
        ExpressionConstraint equation = (ExpressionConstraint) constraint;
        Feature feature = fm.getFeatureMap().get(featureName);
        assertNotNull(feature);
        Set<Feature> selected = Set.of(feature);
        assertEquals(expected, equation.getLeft().evaluate(selected), 0.0001);
        assertEquals(expected, equation.getRight().evaluate(selected), 0.0001);
    }

    @Test
    void floorOnNumericAttributeParsesAndEvaluates() {
        FeatureModel fm = parseModel(
                "features\n"
                        + "    R\n"
                        + "        mandatory\n"
                        + "            B {Price 3.7}\n"
                        + "constraints\n"
                        + "    floor(B.Price) == 3\n");
        assertEquals("floor(B.Price) == 3", fm.getOwnConstraints().get(0).toString());
        assertConstraintEvaluates(fm, "B", 3.0);
    }

    @Test
    void ceilOnNumericAttributeParsesAndEvaluates() {
        FeatureModel fm = parseModel(
                "features\n"
                        + "    R\n"
                        + "        mandatory\n"
                        + "            B {Price 3.7}\n"
                        + "constraints\n"
                        + "    ceil(B.Price) == 4\n");
        assertEquals("ceil(B.Price) == 4", fm.getOwnConstraints().get(0).toString());
        assertConstraintEvaluates(fm, "B", 4.0);
    }

    @Test
    void lenOnStringAttributeParsesAndEvaluates() {
        FeatureModel fm = parseModel(
                "features\n"
                        + "    R\n"
                        + "        mandatory\n"
                        + "            B {Name 'Fun'}\n"
                        + "constraints\n"
                        + "    len(B.Name) == 3\n");
        assertEquals("len(B.Name) == 3", fm.getOwnConstraints().get(0).toString());
        assertConstraintEvaluates(fm, "B", 3.0);
    }
}
