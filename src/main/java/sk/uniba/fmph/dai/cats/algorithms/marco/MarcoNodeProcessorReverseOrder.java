////package sk.uniba.fmph.dai.cats.algorithms.marco;
////
////import org.semanticweb.owlapi.model.OWLAxiom;
////import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolver;
////import sk.uniba.fmph.dai.cats.algorithms.IAbducibleAxioms;
////import sk.uniba.fmph.dai.cats.algorithms.hst.MapArrayNumberedAxioms;
////import sk.uniba.fmph.dai.cats.data.Explanation;
////
////import java.util.*;
////
/////**
//// * Enumerates candidates from large to small.  Tree paths contain axioms that
//// * are excluded from a candidate; the candidate checked by the reasoner is
//// * therefore {allAbducibles - path}.
//// */
////public class MarcoNodeProcessorReverseOrder extends MarcoNodeProcessor {
////
////    private MapArrayNumberedAxioms numbered;
////    private List<OWLAxiom> allAbducibles;
////    private boolean fullCandidateProcessed;
////    private final Set<BitSet> minimalInvalidConflicts = new HashSet<>();
////
////    public MarcoNodeProcessorReverseOrder(AlgorithmSolver solver) {
////        super(solver);
////    }
////
////    @Override
////    public int findExplanations(Explanation excludedAxioms, boolean extractModel) {
////        processFullCandidateOnce();
////
////        Set<OWLAxiom> candidate = new HashSet<>(allAbducibles);
////        candidate.removeAll(excludedAxioms.getAxioms());
////        BitSet mask = toMask(candidate);
////
////        if (map.isKnown(mask)) {
////            return 0;
////        }
////
////        // This candidate is invalid already with the initial ontology.  It is
////        // not an explanation, but its children still have to be searched.
////        if (hasInvalidConflictSubset(mask)) {
////            return 0;
////        }
////
////        // A candidate containing an already found minimal explanation is not
////        // minimal itself.
////        if (map.hasInconsistentSubset(mask)) {
////            return 0;
////        }
////
////        // A subset of a consistent set is consistent.
////        if (map.hasConsistentSuperset(mask)) {
////            map.markConsistent(mask);
////            return 0;
////        }
////
////        if (isConsistent(candidate)) {
////            map.markConsistent(mask);
////        } else {
////            Set<OWLAxiom> minimalCandidate = minimiseInconsistentCandidate(candidate);
////            // A conflict caused by the candidate itself is not an explanation.
////
////            if (!isConsistentWithInitialOntology(minimalCandidate)) {
////               minimalInvalidConflicts.add(toMask(minimalCandidate));
////                return 0;
////            }
////            BitSet minimalMask = toMask(minimalCandidate);
////            map.markInconsistent(minimalMask);
////            solver.explanationManager.addPossibleExplanation(
////                    solver.createExplanationFromAxioms(minimalCandidate)
////            );
////        }
////
////        // An inconsistent candidate can still have a smaller minimal subset,
////        // so its descendants must remain in the tree.
////        return 0;
////    }
////
////    @Override
////    public boolean shouldCloseNode(int explanationsFound) {
////        // Descendants of an inconsistent candidate must be searched, they may
////        // contain a smaller minimal explanation.
////        return false;
////    }
////
////    private void processFullCandidateOnce() {
////        if (fullCandidateProcessed) {
////            return;
////        }
////        fullCandidateProcessed = true;
////
////        Set<OWLAxiom> fullCandidate = new HashSet<>(allAbducibles);
////        BitSet fullMask = toMask(fullCandidate);
////        if (isConsistent(fullCandidate)) {
////            map.markConsistent(fullMask);
////        } else {
////            Set<OWLAxiom> minimalCandidate = minimiseInconsistentCandidate(fullCandidate);
////            if (isConsistentWithInitialOntology(minimalCandidate)) {
////                map.markInconsistent(toMask(minimalCandidate));
////                solver.explanationManager.addPossibleExplanation(
////                        solver.createExplanationFromAxioms(minimalCandidate)
////
////                );
////                System.out.println("===== MARCO intermediate RESULT =====");
////                System.out.println(solver.explanationManager.getPossibleExplanations());
////            } else {
////                minimalInvalidConflicts.add(toMask(minimalCandidate));
////            }
////        }
////    }
////
////    /**
////     * Shrinks an inconsistent candidate to one subset-minimal explanation.
////     * Reverse enumeration needs this eagerly, otherwise it emits large
////     * candidates long before it reaches their minimal subsets.
////     */
////    private Set<OWLAxiom> minimiseInconsistentCandidate(Set<OWLAxiom> candidate) {
////        Set<OWLAxiom> minimal = new HashSet<>(candidate);
////        for (OWLAxiom axiom : new ArrayList<>(candidate)) {
////            Set<OWLAxiom> trial = new HashSet<>(minimal);
////            trial.remove(axiom);
////            if (!isConsistent(trial)) {
////                minimal = trial;
////            }
////        }
////        return minimal;
////    }
////
////    /** Valid explanations must remain consistent with the original ontology. */
////    private boolean isConsistentWithInitialOntology(Set<OWLAxiom> candidate) {
////        try {
////            solver.loader.reasonerManager.resetOntologyToInitial();
////            solver.loader.reasonerManager.addAxiomsToOntology(candidate);
////            return solver.loader.reasonerManager.isOntologyConsistent();
////        } finally {
////            // Normal candidate checks require the ontology containing the
////            // negated observation, i.e. the solver's original ontology.
////            solver.loader.reasonerManager.resetOntologyToOriginal();
////        }
////    }
////
////    private boolean hasInvalidConflictSubset(BitSet candidate) {
////        for (BitSet invalidConflict : minimalInvalidConflicts) {
////            BitSet intersection = (BitSet) candidate.clone();
////            intersection.and(invalidConflict);
////            if (intersection.equals(invalidConflict)) {
////                return true;
////            }
////        }
////        return false;
////    }
////
////
////    private boolean isConsistent(Set<OWLAxiom> candidate) {
////        Set<OWLAxiom> previousPath = new HashSet<>(solver.path);
////        try {
////            solver.path.clear();
////            solver.path.addAll(candidate);
////            return solver.consistencyChecker.checkOntologyConsistencyWithPath(false, true);
////        } finally {
////            solver.path.clear();
////            solver.path.addAll(previousPath);
////        }
////    }
////
////    @Override
////    public void storeAbduciblesIfNeeded(IAbducibleAxioms abducibles) {
////        numbered = (MapArrayNumberedAxioms) abducibles;
////        allAbducibles = new ArrayList<>(numbered.getAxioms());
////        fullCandidateProcessed = false;
////        minimalInvalidConflicts.clear();
////    }
////
////    BitSet toMask(Set<OWLAxiom> axioms) {
////        BitSet mask = new BitSet();
////        for (OWLAxiom axiom : axioms) {
////            mask.set(numbered.getIndex(axiom) - 1);
////        }
////        return mask;
////    }
////}
////
//////public class MarcoNodeProcessorReverseOrder extends MarcoNodeProcessor {
//////
//////    private MapArrayNumberedAxioms numbered;
//////    private List<OWLAxiom> allAbducibles;
//////    private boolean searchDone;
//////
//////    public MarcoNodeProcessorReverseOrder(AlgorithmSolver solver) {
//////        super(solver);
//////    }
//////
//////    private final Map<OWLAxiom, Integer> indexOf = new HashMap<>();
//////
//////    @Override
//////    public void storeAbduciblesIfNeeded(IAbducibleAxioms abducibles) {
//////        numbered = (MapArrayNumberedAxioms) abducibles;
//////        allAbducibles = new ArrayList<>(numbered.getAxioms());
//////        indexOf.clear();
//////        for (int i = 0; i < allAbducibles.size(); i++) {
//////            indexOf.put(allAbducibles.get(i), i);
//////        }
//////        searchDone = false;
//////    }
//////
//////    private BitSet maskOf(Set<OWLAxiom> axioms) {
//////        BitSet mask = new BitSet(allAbducibles.size());
//////        for (OWLAxiom axiom : axioms) {
//////            mask.set(indexOf.get(axiom));
//////        }
//////        return mask;
//////    }
//////
////////    @Override
////////    public int findExplanations(Explanation excludedAxioms, boolean extractModel) {
////////        if (searchDone) return 0;
////////        searchDone = true;
////////
////////        int found = 0;
////////        SeedMap seeds = new SeedMap(allAbducibles.size());
////////        BitSet seed;
////////        while ((seed = seeds.nextSeed()) != null) {
////////            Set<OWLAxiom> candidate = toAxioms(seed);
////////            if (isConsistent(candidate)) {                    // does not entail the observation
////////                Set<OWLAxiom> mss = grow(candidate);
////////                seeds.blockSubsetsOf(toMask(mss));
////////            } else {                                          // entails the observation
////////                Set<OWLAxiom> mus = shrink(candidate);
////////                seeds.blockSupersetsOf(toMask(mus));
////////                if (isConsistentWithInitialOntology(mus)) {
////////                    solver.explanationManager.addPossibleExplanation(
////////                            solver.createExplanationFromAxioms(mus));
////////                    found++;
////////                }
////////            }
////////        }
////////        return found;
////////    }
//////
//////    @Override
//////    public int findExplanations(Explanation excludedAxioms, boolean extractModel) {
//////        System.out.println("[MARCO] findExplanations called, searchDone=" + searchDone
//////                + ", abducibles=" + (allAbducibles == null ? "null" : allAbducibles.size()));
//////        if (searchDone) return 0;
//////        searchDone = true;
//////
//////        int found = 0;
//////        SeedMap seeds = new SeedMap(allAbducibles.size());
//////        BitSet seed;
//////        while ((seed = seeds.nextSeed()) != null) {
//////            Set<OWLAxiom> candidate = toAxioms(seed);
//////            boolean cons = isConsistent(candidate);
//////            System.out.println("[MARCO] seed=" + seed + " consistent(no entailment)=" + cons);
//////            if (cons) {
//////                Set<OWLAxiom> mss = grow(candidate);
//////                System.out.println("[MARCO]   MSS=" + maskOf(mss));
//////                seeds.blockSubsetsOf(maskOf(mss));
//////            } else {
//////                Set<OWLAxiom> mus = shrink(candidate);
//////                boolean valid = isConsistentWithInitialOntology(mus);
//////                System.out.println("[MARCO]   MUS=" + maskOf(mus) + " validWithInitial=" + valid);
//////                seeds.blockSupersetsOf(maskOf(mus));
//////                if (valid) {
//////                    solver.explanationManager.addPossibleExplanation(
//////                            solver.createExplanationFromAxioms(mus));
//////                    found++;
//////                }
//////            }
//////        }
//////        System.out.println("[MARCO] done, found=" + found);
//////        return found;
//////    }
//////
//////    @Override
//////    public boolean shouldCloseNode(int explanationsFound) {
//////        return true;   // everything was done at the root; no tree expansion needed
//////
//////    }
//////
//////    private Set<OWLAxiom> shrink(Set<OWLAxiom> candidate) {
//////        Set<OWLAxiom> minimal = new HashSet<>(candidate);
//////        for (OWLAxiom axiom : new ArrayList<>(candidate)) {
//////            Set<OWLAxiom> trial = new HashSet<>(minimal);
//////            trial.remove(axiom);
//////            if (!isConsistent(trial)) minimal = trial;
//////        }
//////        return minimal;
//////    }
//////
//////    private Set<OWLAxiom> grow(Set<OWLAxiom> candidate) {
//////        Set<OWLAxiom> grown = new HashSet<>(candidate);
//////        for (OWLAxiom axiom : allAbducibles) {
//////            if (grown.contains(axiom)) continue;
//////            grown.add(axiom);
//////            if (!isConsistent(grown)) grown.remove(axiom);
//////        }
//////        return grown;
//////    }
//////
//////    private Set<OWLAxiom> toAxioms(BitSet mask) {
//////        Set<OWLAxiom> s = new HashSet<>();
//////        for (int i = mask.nextSetBit(0); i >= 0; i = mask.nextSetBit(i + 1)) {
//////            s.add(allAbducibles.get(i));
//////        }
//////        return s;
//////    }
//////
//////    // isConsistent(...), isConsistentWithInitialOntology(...) and toMask(...) stay as you have them.
//////    // Drop minimalInvalidConflicts, processFullCandidateOnce and hasInvalidConflictSubset.
//////
//////    private boolean isConsistentWithInitialOntology(Set<OWLAxiom> candidate) {
//////        try {
//////            solver.loader.reasonerManager.resetOntologyToInitial();
//////            solver.loader.reasonerManager.addAxiomsToOntology(candidate);
//////            return solver.loader.reasonerManager.isOntologyConsistent();
//////        } finally {
//////            // Normal candidate checks require the ontology containing the
//////            // negated observation, i.e. the solver's original ontology.
//////            solver.loader.reasonerManager.resetOntologyToOriginal();
//////        }
//////    }
//////
//////    private boolean isConsistent(Set<OWLAxiom> candidate) {
//////        Set<OWLAxiom> previousPath = new HashSet<>(solver.path);
//////        try {
//////            solver.path.clear();
//////            solver.path.addAll(candidate);
//////            return solver.consistencyChecker.checkOntologyConsistencyWithPath(false, true);
//////        } finally {
//////            solver.path.clear();
//////            solver.path.addAll(previousPath);
//////        }
//////    }
//////    }

package sk.uniba.fmph.dai.cats.algorithms.marco;

import org.semanticweb.owlapi.model.OWLAxiom;
import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolver;
import sk.uniba.fmph.dai.cats.algorithms.INodeProcessor;
import sk.uniba.fmph.dai.cats.algorithms.hst.MapArrayNumberedAxioms;
import sk.uniba.fmph.dai.cats.data.Explanation;
import sk.uniba.fmph.dai.cats.data_processing.ExplanationManager;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reverse (top-down) MARCO.
 *
 * Terminology (same as in the original code):
 *   "entails"      = the set of abducibles entails the observation
 *                    (checkOntologyConsistencyWithPath(...) returns false)
 *   "non-entailing" = the set does NOT entail the observation (returns true)
 *
 * Entailment is monotone: every superset of an entailing set entails as well.
 *
 * Tree encoding:
 *   node.path  = the axioms REMOVED from the full abducible set (root: nothing removed)
 *   candidate  = ALL abducibles \ node.path
 *
 * So the root is the biggest set (all abducibles) and every level down removes one more
 * axiom. The tree builder is breadth-first, so candidates are visited from the biggest
 * to the smallest.
 *
 * For a candidate C:
 *   - C does not entail   -> no subset of C can be an explanation, dead end
 *                            (C is grown to a maximal non-entailing set to prune more).
 *   - C entails           -> C is SHRUNK to a minimal explanation E (this is reported).
 *                            Every other minimal explanation inside C is not a superset of E,
 *                            so it misses at least one axiom e of E, i.e. it lies in C \ {e}.
 *                            The children of the node are therefore C \ {e} for e in E.
 */
public class MarcoNodeProcessorReverseOrder implements INodeProcessor {

    final AlgorithmSolver solver;
    private final ExplanationManager explanationManager;
    private MapArrayNumberedAxioms numbered;

    /** minimal explanations found so far (as masks) */
    private final List<BitSet> explanations = new ArrayList<>();
    /** known (maximal) sets that do not entail the observation */
    private final List<BitSet> nonEntailing = new ArrayList<>();
    /** tree nodes (removed-sets) already generated */
    final Set<BitSet> visited = new HashSet<>();
    /** removed-set -> minimal explanation inside its candidate, or null for a dead end */
    private final Map<BitSet, BitSet> analysed = new HashMap<>();

    /** set by findExplanations, read by shouldCloseNode */
    private boolean deadEnd = false;

    public MarcoNodeProcessorReverseOrder(AlgorithmSolver solver) {
        this.solver = solver;
        this.explanationManager = solver.explanationManager;
    }

    @Override
    public boolean canCreateRoot(boolean extractModel) {
        return solver.consistencyChecker.checkOntologyConsistency(extractModel);
    }

    /**
     * The label holds the removed axioms. Prune if the remaining candidate lies inside
     * a known non-entailing set, because then it cannot contain any explanation.
     */
    @Override
    public boolean shouldPruneBranch(Explanation explanation) {
        BitSet removed = toMask(new HashSet<>(explanation.getAxioms()));
        return isInsideNonEntailing(complement(removed));
    }

    /**
     * Analyses the candidate (all abducibles minus the label's axioms).
     * Returns the number of NEW minimal explanations found. If the candidate does not
     * entail the observation, the node is marked as a dead end (see shouldCloseNode).
     */
    @Override
    public int findExplanations(Explanation explanation, boolean extractModel) {
        BitSet removed = toMask(new HashSet<>(explanation.getAxioms()));

        int before = explanations.size();
        BitSet minimal = analyse(removed);

        deadEnd = (minimal == null);
        return explanations.size() - before;
    }

    /** Close (do not expand) only nodes whose candidate does not entail the observation. */
    @Override
    public boolean shouldCloseNode(int explanationsFound) {
        return deadEnd;
    }

    @Override
    public void postProcessExplanations() {
        explanationManager.prepareExplanationsToProcess();
        explanationManager.filterToConsistentExplanations();
        explanationManager.filterToMinimalRelevantExplanations();
    }

    @Override
    public void storeAbduciblesIfNeeded(sk.uniba.fmph.dai.cats.algorithms.IAbducibleAxioms abducibles) {
        numbered = (MapArrayNumberedAxioms) abducibles;

        int i = 1;
        for (OWLAxiom ax : numbered.getAxioms()) {
            numbered.assignIndex(ax, i++);
        }
        explanations.clear();
        nonEntailing.clear();
        visited.clear();
        analysed.clear();
        deadEnd = false;
    }

    // ------------------------------------------------------------------
    // core analysis
    // ------------------------------------------------------------------

    /**
     * Returns a minimal explanation contained in the candidate (all \ removed),
     * or null if the candidate does not entail the observation.
     * The result is cached so the tree builder can reuse it without new reasoner calls.
     */
    BitSet analyse(BitSet removed) {
        if (analysed.containsKey(removed)) {
            return analysed.get(removed);
        }
        BitSet result = computeMinimalExplanation(complement(removed));
        analysed.put((BitSet) removed.clone(), result);
        return result;
    }

    /** Used by the tree builder: returns the analysis and drops it from the cache. */
    BitSet consumeAnalysis(BitSet removed) {
        if (analysed.containsKey(removed)) {
            return analysed.remove(removed);
        }
        return computeMinimalExplanation(complement(removed));
    }

    private BitSet computeMinimalExplanation(BitSet candidate) {

        // 1) a known explanation inside the candidate -> entails, no reasoner call needed.
        //    Prefer the smallest one (it gives the fewest children).
        BitSet best = null;
        for (BitSet e : explanations) {
            if (isSubset(e, candidate)) {
                if (best == null || e.cardinality() < best.cardinality()) {
                    best = e;
                }
            }
        }
        if (best != null) {
            return best;
        }

        // 2) the candidate lies in a known non-entailing region -> no explanation inside
        if (isInsideNonEntailing(candidate)) {
            return null;
        }

        // 3) ask the reasoner
        Set<OWLAxiom> set = toAxioms(candidate);

        if (doesNotEntail(set)) {
            // dead end; grow to a maximal non-entailing set so that more nodes get pruned
            addNonEntailingRegion(toMask(grow(set)));
            return null;
        }

        // 4) the candidate entails the observation -> shrink to a minimal explanation
        Set<OWLAxiom> shrunk = shrink(set);
        BitSet mask = toMask(shrunk);

        explanations.add(mask);
        explanationManager.addPossibleExplanation(
                solver.createExplanationFromAxioms(shrunk)
        );
        return mask;
    }

    // ------------------------------------------------------------------
    // grow / shrink
    // ------------------------------------------------------------------

    /** Deletion-based shrink: removes every axiom that is not needed to entail the observation. */
    private Set<OWLAxiom> shrink(Set<OWLAxiom> start) {
        Set<OWLAxiom> shrunk = new HashSet<>(start);
        for (int i = 1; i <= numbered.size(); i++) {
            OWLAxiom ax = numbered.getAxiomByIndex(i);
            if (ax == null || !shrunk.contains(ax)) continue;
            shrunk.remove(ax);
            if (doesNotEntail(shrunk)) {
                shrunk.add(ax);          // ax is necessary, put it back
            }
        }
        return shrunk;
    }

    /** Adds axioms while the set still does not entail the observation. */
    private Set<OWLAxiom> grow(Set<OWLAxiom> start) {
        Set<OWLAxiom> grown = new HashSet<>(start);
        for (int i = 1; i <= numbered.size(); i++) {
            OWLAxiom ax = numbered.getAxiomByIndex(i);
            if (ax == null || grown.contains(ax)) continue;
            grown.add(ax);
            if (!doesNotEntail(grown)) grown.remove(ax);
        }
        return grown;
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    BitSet toMask(Set<OWLAxiom> set) {
        BitSet mask = new BitSet();
        for (OWLAxiom ax : set) {
            int index = numbered.getIndex(ax); // 1-based
            mask.set(index - 1);
        }
        return mask;
    }

    /** all abducibles minus the given mask */
    BitSet complement(BitSet mask) {
        BitSet c = new BitSet();
        c.set(0, numbered.size());
        c.andNot(mask);
        return c;
    }

    boolean isInsideNonEntailing(BitSet candidate) {
        for (BitSet m : nonEntailing) {
            if (isSubset(candidate, m)) {
                return true;
            }
        }
        return false;
    }

    private void addNonEntailingRegion(BitSet newRegion) {
        for (BitSet existing : nonEntailing) {
            if (isSubset(newRegion, existing)) {
                return;
            }
        }
        nonEntailing.removeIf(existing -> isSubset(existing, newRegion));
        nonEntailing.add(newRegion);
    }

    private Set<OWLAxiom> toAxioms(BitSet mask) {
        Set<OWLAxiom> s = new HashSet<>();
        for (int i = mask.nextSetBit(0); i >= 0; i = mask.nextSetBit(i + 1)) {
            s.add(numbered.getAxiomByIndex(i + 1));
        }
        return s;
    }

    private static boolean isSubset(BitSet a, BitSet b) {
        BitSet t = (BitSet) a.clone();
        t.andNot(b);
        return t.isEmpty();
    }

    /** true = the set does NOT entail the observation. Leaves solver.path as it was. */
    private boolean doesNotEntail(Set<OWLAxiom> candidate) {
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
}


//package sk.uniba.fmph.dai.cats.algorithms.marco;
//
//import org.semanticweb.owlapi.model.OWLAxiom;
//import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolver;
//import sk.uniba.fmph.dai.cats.algorithms.INodeProcessor;
//import sk.uniba.fmph.dai.cats.algorithms.hst.MapArrayNumberedAxioms;
//import sk.uniba.fmph.dai.cats.data.Explanation;
//import sk.uniba.fmph.dai.cats.data_processing.ExplanationManager;
//
//import java.util.ArrayList;
//import java.util.BitSet;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//
///**
// * Reverse (top-down) MARCO.
// *
// * Terminology (same as in the original code):
// *   "entails"       = the set of abducibles entails the observation
// *                     (checkOntologyConsistencyWithPath(...) returns false)
// *   "non-entailing" = the set does NOT entail the observation (returns true)
// *
// * Entailment is monotone: every superset of an entailing set entails as well.
// *
// * Tree encoding:
// *   node.path  = the axioms REMOVED from the full abducible set (root: nothing removed)
// *   candidate  = ALL abducibles \ node.path
// *
// * For a candidate C:
// *   - C does not entail   -> no subset of C can be an explanation, dead end.
// *                            C itself is remembered as a non-entailing region.
// *   - C entails           -> C is SHRUNK to a minimal explanation E (this is reported).
// *                            Every other minimal explanation inside C is not a superset of E,
// *                            so it misses at least one axiom e of E, i.e. it lies in C \ {e}.
// *                            The children of the node are therefore C \ {e} for e in E.
// */
//public class MarcoNodeProcessorReverseOrder implements INodeProcessor {
//
//    final AlgorithmSolver solver;
//    private final ExplanationManager explanationManager;
//    private MapArrayNumberedAxioms numbered;
//
//    /** minimal explanations found so far (as masks) */
//    private final List<BitSet> explanations = new ArrayList<>();
//    /** known sets that do not entail the observation (kept as an antichain of maximal ones) */
//    private final List<BitSet> nonEntailing = new ArrayList<>();
//    /** tree nodes (removed-sets) already generated */
//    final Set<BitSet> visited = new HashSet<>();
//    /** removed-set -> minimal explanation inside its candidate, or null for a dead end */
//    private final Map<BitSet, BitSet> analysed = new HashMap<>();
//
//    /** set by findExplanations, read by shouldCloseNode */
//    private boolean deadEnd = false;
//
//    public MarcoNodeProcessorReverseOrder(AlgorithmSolver solver) {
//        this.solver = solver;
//        this.explanationManager = solver.explanationManager;
//    }
//
//    @Override
//    public boolean canCreateRoot(boolean extractModel) {
//        return solver.consistencyChecker.checkOntologyConsistency(extractModel);
//    }
//
//    /**
//     * The label holds the removed axioms. Prune if the remaining candidate lies inside
//     * a known non-entailing set, because then it cannot contain any explanation.
//     */
//    @Override
//    public boolean shouldPruneBranch(Explanation explanation) {
//        BitSet removed = toMask(new HashSet<>(explanation.getAxioms()));
//        return isInsideNonEntailing(complement(removed));
//    }
//
//    /**
//     * Analyses the candidate (all abducibles minus the label's axioms).
//     * Returns the number of NEW minimal explanations found. If the candidate does not
//     * entail the observation, the node is marked as a dead end (see shouldCloseNode).
//     */
//    @Override
//    public int findExplanations(Explanation explanation, boolean extractModel) {
//        BitSet removed = toMask(new HashSet<>(explanation.getAxioms()));
//
//        int before = explanations.size();
//        BitSet minimal = analyse(removed);
//
//        deadEnd = (minimal == null);
//        return explanations.size() - before;
//    }
//
//    /** Close (do not expand) only nodes whose candidate does not entail the observation. */
//    @Override
//    public boolean shouldCloseNode(int explanationsFound) {
//        return deadEnd;
//    }
//
//    @Override
//    public void postProcessExplanations() {
//        explanationManager.prepareExplanationsToProcess();
//        explanationManager.filterToConsistentExplanations();
//        explanationManager.filterToMinimalRelevantExplanations();
//    }
//
//    @Override
//    public void storeAbduciblesIfNeeded(sk.uniba.fmph.dai.cats.algorithms.IAbducibleAxioms abducibles) {
//        numbered = (MapArrayNumberedAxioms) abducibles;
//
//        int i = 1;
//        for (OWLAxiom ax : numbered.getAxioms()) {
//            numbered.assignIndex(ax, i++);
//        }
//        explanations.clear();
//        nonEntailing.clear();
//        visited.clear();
//        analysed.clear();
//        deadEnd = false;
//    }
//
//    // ------------------------------------------------------------------
//    // core analysis
//    // ------------------------------------------------------------------
//
//    /**
//     * Returns a minimal explanation contained in the candidate (all \ removed),
//     * or null if the candidate does not entail the observation.
//     * The result is cached so the tree builder can reuse it without new reasoner calls.
//     */
//    BitSet analyse(BitSet removed) {
//        if (analysed.containsKey(removed)) {
//            return analysed.get(removed);
//        }
//        BitSet result = computeMinimalExplanation(complement(removed));
//        analysed.put((BitSet) removed.clone(), result);
//        return result;
//    }
//
//    /** Used by the tree builder: returns the analysis and drops it from the cache. */
//    BitSet consumeAnalysis(BitSet removed) {
//        if (analysed.containsKey(removed)) {
//            return analysed.remove(removed);
//        }
//        return computeMinimalExplanation(complement(removed));
//    }
//
//    private BitSet computeMinimalExplanation(BitSet candidate) {
//
//        // 1) a known explanation inside the candidate -> entails, no reasoner call needed.
//        //    Prefer the smallest one (it gives the fewest children).
//        BitSet best = null;
//        for (BitSet e : explanations) {
//            if (isSubset(e, candidate)) {
//                if (best == null || e.cardinality() < best.cardinality()) {
//                    best = e;
//                }
//            }
//        }
//        if (best != null) {
//            return best;
//        }
//
//        // 2) the candidate lies in a known non-entailing region -> no explanation inside
//        if (isInsideNonEntailing(candidate)) {
//            return null;
//        }
//
//        // 3) ask the reasoner
//        Set<OWLAxiom> set = toAxioms(candidate);
//
//        if (doesNotEntail(set)) {
//            // dead end; remember the candidate itself so its subsets are pruned
//            addNonEntailingRegion((BitSet) candidate.clone());
//            return null;
//        }
//
//        // 4) the candidate entails the observation -> shrink to a minimal explanation
//        Set<OWLAxiom> shrunk = shrink(set);
//        BitSet mask = toMask(shrunk);
//
//        explanations.add(mask);
//        explanationManager.addPossibleExplanation(
//                solver.createExplanationFromAxioms(shrunk)
//        );
//        return mask;
//    }
//
//    // ------------------------------------------------------------------
//    // shrink
//    // ------------------------------------------------------------------
//
////    /** Deletion-based shrink: removes every axiom that is not needed to entail the observation. */
////    private Set<OWLAxiom> shrink(Set<OWLAxiom> start) {
////        Set<OWLAxiom> shrunk = new HashSet<>(start);
////        for (int i = 1; i <= numbered.size(); i++) {
////            OWLAxiom ax = numbered.getAxiomByIndex(i);
////            if (ax == null || !shrunk.contains(ax)) continue;
////            shrunk.remove(ax);
////            if (doesNotEntail(shrunk)) {
////                shrunk.add(ax);          // ax is necessary, put it back
////            }
////        }
////        return shrunk;
////    }
//
//    private Set<OWLAxiom> shrink(Set<OWLAxiom> start) {
//        List<OWLAxiom> list = new ArrayList<>(start);
//        return new HashSet<>(quickXplain(new HashSet<>(), false, list));
//    }
//
//    /** minimal subset of c such that (background ∪ subset) entails the observation */
//    private List<OWLAxiom> quickXplain(Set<OWLAxiom> background, boolean backgroundChanged,
//                                       List<OWLAxiom> c) {
//        if (backgroundChanged && !doesNotEntail(background)) {
//            return new ArrayList<>();            // background alone already entails
//        }
//        if (c.size() == 1) {
//            return new ArrayList<>(c);
//        }
//        int mid = c.size() / 2;
//        List<OWLAxiom> c1 = c.subList(0, mid);
//        List<OWLAxiom> c2 = c.subList(mid, c.size());
//
//        Set<OWLAxiom> bg1 = new HashSet<>(background);
//        bg1.addAll(c1);
//        List<OWLAxiom> d2 = quickXplain(bg1, !c1.isEmpty(), c2);
//
//        Set<OWLAxiom> bg2 = new HashSet<>(background);
//        bg2.addAll(d2);
//        List<OWLAxiom> d1 = quickXplain(bg2, !d2.isEmpty(), c1);
//
//        d1.addAll(d2);
//        return d1;
//    }
//
//    // ------------------------------------------------------------------
//    // helpers
//    // ------------------------------------------------------------------
//
//    BitSet toMask(Set<OWLAxiom> set) {
//        BitSet mask = new BitSet();
//        for (OWLAxiom ax : set) {
//            int index = numbered.getIndex(ax); // 1-based
//            mask.set(index - 1);
//        }
//        return mask;
//    }
//
//    /** all abducibles minus the given mask */
//    BitSet complement(BitSet mask) {
//        BitSet c = new BitSet();
//        c.set(0, numbered.size());
//        c.andNot(mask);
//        return c;
//    }
//
//    boolean isInsideNonEntailing(BitSet candidate) {
//        for (BitSet m : nonEntailing) {
//            if (isSubset(candidate, m)) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//    private void addNonEntailingRegion(BitSet newRegion) {
//        for (BitSet existing : nonEntailing) {
//            if (isSubset(newRegion, existing)) {
//                return;
//            }
//        }
//        nonEntailing.removeIf(existing -> isSubset(existing, newRegion));
//        nonEntailing.add(newRegion);
//    }
//
//    private Set<OWLAxiom> toAxioms(BitSet mask) {
//        Set<OWLAxiom> s = new HashSet<>();
//        for (int i = mask.nextSetBit(0); i >= 0; i = mask.nextSetBit(i + 1)) {
//            s.add(numbered.getAxiomByIndex(i + 1));
//        }
//        return s;
//    }
//
//    private static boolean isSubset(BitSet a, BitSet b) {
//        BitSet t = (BitSet) a.clone();
//        t.andNot(b);
//        return t.isEmpty();
//    }
//
//    /** true = the set does NOT entail the observation. Leaves solver.path as it was. */
//    private boolean doesNotEntail(Set<OWLAxiom> candidate) {
//        Set<OWLAxiom> previousPath = new HashSet<>(solver.path);
//        try {
//            solver.path.clear();
//            solver.path.addAll(candidate);
//            return solver.consistencyChecker.checkOntologyConsistencyWithPath(false, true);
//        } finally {
//            solver.path.clear();
//            solver.path.addAll(previousPath);
//        }
//    }
//}