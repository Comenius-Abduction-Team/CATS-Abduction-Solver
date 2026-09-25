package sk.uniba.fmph.dai.cats.algorithms.marco;

import org.semanticweb.owlapi.model.OWLAxiom;
import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolver;
import sk.uniba.fmph.dai.cats.algorithms.IAbducibleAxioms;
import sk.uniba.fmph.dai.cats.algorithms.hst.MapArrayNumberedAxioms;
import sk.uniba.fmph.dai.cats.data.Explanation;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Enumerates candidates from large to small.  Tree paths contain axioms that
 * are excluded from a candidate; the candidate checked by the reasoner is
 * therefore {allAbducibles - path}.
 */
public class MarcoNodeProcessorReverseOrder extends MarcoNodeProcessor {

    private MapArrayNumberedAxioms numbered;
    private List<OWLAxiom> allAbducibles;
    private boolean fullCandidateProcessed;
    private final Set<BitSet> minimalInvalidConflicts = new HashSet<>();

    public MarcoNodeProcessorReverseOrder(AlgorithmSolver solver) {
        super(solver);
    }

    @Override
    public int findExplanations(Explanation excludedAxioms, boolean extractModel) {
        processFullCandidateOnce();

        Set<OWLAxiom> candidate = new HashSet<>(allAbducibles);
        candidate.removeAll(excludedAxioms.getAxioms());
        BitSet mask = toMask(candidate);

        if (map.isKnown(mask)) {
            return 0;
        }

        // This candidate is invalid already with the initial ontology.  It is
        // not an explanation, but its children still have to be searched.
        if (hasInvalidConflictSubset(mask)) {
            return 0;
        }

        // A candidate containing an already found minimal explanation is not
        // minimal itself.
        if (map.hasInconsistentSubset(mask)) {
            return 0;
        }

        // A subset of a consistent set is consistent.
        if (map.hasConsistentSuperset(mask)) {
            map.markConsistent(mask);
            return 0;
        }

        if (isConsistent(candidate)) {
            map.markConsistent(mask);
        } else {
            Set<OWLAxiom> minimalCandidate = minimiseInconsistentCandidate(candidate);
            // A conflict caused by the candidate itself is not an explanation.

            if (!isConsistentWithInitialOntology(minimalCandidate)) {
                minimalInvalidConflicts.add(toMask(minimalCandidate));
                return 0;
            }
            BitSet minimalMask = toMask(minimalCandidate);
            map.markInconsistent(minimalMask);
            solver.explanationManager.addPossibleExplanation(
                    solver.createExplanationFromAxioms(minimalCandidate)
            );
        }

        // An inconsistent candidate can still have a smaller minimal subset,
        // so its descendants must remain in the tree.
        return 0;
    }

    @Override
    public boolean shouldCloseNode(int explanationsFound) {
        // Descendants of an inconsistent candidate must be searched, they may
        // contain a smaller minimal explanation.
        return false;
    }

    private void processFullCandidateOnce() {
        if (fullCandidateProcessed) {
            return;
        }
        fullCandidateProcessed = true;

        Set<OWLAxiom> fullCandidate = new HashSet<>(allAbducibles);
        BitSet fullMask = toMask(fullCandidate);
        if (isConsistent(fullCandidate)) {
            map.markConsistent(fullMask);
        } else {
            Set<OWLAxiom> minimalCandidate = minimiseInconsistentCandidate(fullCandidate);
            if (isConsistentWithInitialOntology(minimalCandidate)) {
                map.markInconsistent(toMask(minimalCandidate));
                solver.explanationManager.addPossibleExplanation(
                        solver.createExplanationFromAxioms(minimalCandidate)
                );
            } else {
                minimalInvalidConflicts.add(toMask(minimalCandidate));
            }
        }
    }

    /**
     * Shrinks an inconsistent candidate to one subset-minimal explanation.
     * Reverse enumeration needs this eagerly, otherwise it emits large
     * candidates long before it reaches their minimal subsets.
     */
    private Set<OWLAxiom> minimiseInconsistentCandidate(Set<OWLAxiom> candidate) {
        Set<OWLAxiom> minimal = new HashSet<>(candidate);
        for (OWLAxiom axiom : new ArrayList<>(candidate)) {
            Set<OWLAxiom> trial = new HashSet<>(minimal);
            trial.remove(axiom);
            if (!isConsistent(trial)) {
                minimal = trial;
            }
        }
        return minimal;
    }

    /** Valid explanations must remain consistent with the original ontology. */
    private boolean isConsistentWithInitialOntology(Set<OWLAxiom> candidate) {
        try {
            solver.loader.reasonerManager.resetOntologyToInitial();
            solver.loader.reasonerManager.addAxiomsToOntology(candidate);
            return solver.loader.reasonerManager.isOntologyConsistent();
        } finally {
            // Normal candidate checks require the ontology containing the
            // negated observation, i.e. the solver's original ontology.
            solver.loader.reasonerManager.resetOntologyToOriginal();
        }
    }

    private boolean hasInvalidConflictSubset(BitSet candidate) {
        for (BitSet invalidConflict : minimalInvalidConflicts) {
            BitSet intersection = (BitSet) candidate.clone();
            intersection.and(invalidConflict);
            if (intersection.equals(invalidConflict)) {
                return true;
            }
        }
        return false;
    }


    private boolean isConsistent(Set<OWLAxiom> candidate) {
        Set<OWLAxiom> previousPath = new HashSet<>(solver.path);
        try {
            solver.path.clear();
            solver.path.addAll(candidate);
            return solver.consistencyChecker.checkOntologyConsistencyWithPath(false, true);
        } finally {
            solver.path.clear();
            solver.path.addAll(previousPath);
        }
    }

    @Override
    public void storeAbduciblesIfNeeded(IAbducibleAxioms abducibles) {
        numbered = (MapArrayNumberedAxioms) abducibles;
        allAbducibles = new ArrayList<>(numbered.getAxioms());
        fullCandidateProcessed = false;
        minimalInvalidConflicts.clear();
    }

    BitSet toMask(Set<OWLAxiom> axioms) {
        BitSet mask = new BitSet();
        for (OWLAxiom axiom : axioms) {
            mask.set(numbered.getIndex(axiom) - 1);
        }
        return mask;
    }
}
