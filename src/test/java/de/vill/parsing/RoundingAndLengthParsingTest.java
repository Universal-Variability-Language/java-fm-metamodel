package de.vill.parsing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Paths;
import java.util.Set;

import org.junit.jupiter.api.Test;

import de.vill.main.UVLModelFactory;
import de.vill.model.Feature;
import de.vill.model.FeatureModel;
import de.vill.model.constraint.Constraint;
import de.vill.model.constraint.ExpressionConstraint;

public class RoundingAndLengthParsingTest {

    private static final String AGGREGATE_MODEL_DIRECTORY =
            "src/test/resources/test_resources/parsing/arithmetic_level/aggregate_functions";

    private FeatureModel parseModel(String filename) {
        return new UVLModelFactory().parse(Paths.get(AGGREGATE_MODEL_DIRECTORY, filename));
    }

    private void assertConstraintEvaluates(Constraint constraint, Feature feature, double expected) {
        assertTrue(constraint instanceof ExpressionConstraint);
        ExpressionConstraint equation = (ExpressionConstraint) constraint;
        assertNotNull(feature);
        Set<Feature> selected = Set.of(feature);
        assertEquals(expected, equation.getLeft().evaluate(selected), 0.0001);
        assertEquals(expected, equation.getRight().evaluate(selected), 0.0001);
    }

    @Test
    void floorOnNumericAttributeParsesAndEvaluates() {
        FeatureModel fm = parseModel("floor.uvl");
        assertEquals("floor(B.Price) == 3", fm.getOwnConstraints().get(0).toString());
        assertConstraintEvaluates(fm.getConstraints().get(0), fm.getFeatureMap().get("B"), 3.0);
    }

    @Test
    void ceilOnNumericAttributeParsesAndEvaluates() {
        FeatureModel fm = parseModel("ceil.uvl");
        assertEquals("ceil(B.Price) == 4", fm.getOwnConstraints().get(0).toString());
        assertConstraintEvaluates(fm.getConstraints().get(0), fm.getFeatureMap().get("B"), 4.0);
    }

    @Test
    void lenOnStringAttributeParsesAndEvaluates() {
        FeatureModel fm = parseModel("len.uvl");
        assertEquals("len(B.Name) == 3", fm.getOwnConstraints().get(0).toString());
        assertConstraintEvaluates(fm.getConstraints().get(0), fm.getFeatureMap().get("B"), 3.0);
    }
}
