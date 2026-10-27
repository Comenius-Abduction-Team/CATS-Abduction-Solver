package sk.uniba.fmph.dai.cats.algorithms.marco;

import org.semanticweb.owlapi.model.OWLAxiom;
import sk.uniba.fmph.dai.cats.algorithms.hst.MapArrayNumberedAxioms;

import java.util.Set;
import java.util.function.Predicate;

public interface ShrinkStrategy {

    Set<OWLAxiom> shrink(
            Set<OWLAxiom> candidate,
            MapArrayNumberedAxioms numbered,
            Predicate<Set<OWLAxiom>> doesNotEntail
    );
}
