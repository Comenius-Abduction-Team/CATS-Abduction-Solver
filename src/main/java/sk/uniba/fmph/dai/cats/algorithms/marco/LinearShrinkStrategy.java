package sk.uniba.fmph.dai.cats.algorithms.marco;

import org.semanticweb.owlapi.model.OWLAxiom;
import sk.uniba.fmph.dai.cats.algorithms.hst.MapArrayNumberedAxioms;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

public class LinearShrinkStrategy implements ShrinkStrategy {

    @Override
    public Set<OWLAxiom> shrink(
            Set<OWLAxiom> candidate,
            MapArrayNumberedAxioms numbered,
            Predicate<Set<OWLAxiom>> doesNotEntail
    ) {

        Set<OWLAxiom> shrunk = new HashSet<>(candidate);

        for (int i = 1; i <= numbered.size(); i++) {

            OWLAxiom ax = numbered.getAxiomByIndex(i);

            if (ax == null || !shrunk.contains(ax)) {
                continue;
            }

            shrunk.remove(ax);

            if (doesNotEntail.test(shrunk)) {
                shrunk.add(ax);
            }
        }

        return shrunk;
    }
}