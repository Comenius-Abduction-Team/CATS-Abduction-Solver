package sk.uniba.fmph.dai.cats.algorithms.marco;

import org.semanticweb.owlapi.model.OWLAxiom;
import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolver;
import sk.uniba.fmph.dai.cats.algorithms.INodeProcessor;
import sk.uniba.fmph.dai.cats.algorithms.TransformedAbducibles;
import sk.uniba.fmph.dai.cats.algorithms.hst.MapArrayNumberedAxioms;
import sk.uniba.fmph.dai.cats.data.Explanation;
import sk.uniba.fmph.dai.cats.data_processing.ExplanationManager;
import sk.uniba.fmph.dai.cats.common.StringFactory;
import sk.uniba.fmph.dai.cats.events.EventPublisher;
import sk.uniba.fmph.dai.cats.events.EventType;

import java.util.BitSet;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;

//public class MarcoNodeProcessor implements INodeProcessor {
//
//    final AlgorithmSolver solver;
//    final SubsetMapManager map;
//    private final ExplanationManager explanationManager;
//    private MapArrayNumberedAxioms numbered;
//    private final List<BitSet> nonEntailing = new ArrayList<>(); // grown sets that do not entail the observation
//    final Set<BitSet> visited = new HashSet<>();                  // tree nodes already generated
//
//
//    public MarcoNodeProcessor(AlgorithmSolver solver){
//        this.solver = solver;
//        this.map = new SubsetMapManager();;
//        explanationManager = solver.explanationManager;
//    }
//
//    @Override
//    public boolean canCreateRoot(boolean extractModel) {
//        //System.out.print("\ncalling Marco canCreateRoot()");
//
//        return solver.consistencyChecker.checkOntologyConsistency(extractModel);
//
//    }
//
////    /*@Override
////    public boolean shouldPruneBranch(Explanation explanation) {
////        return false;
////    }*/
//
//    @Override
//    public boolean shouldPruneBranch(Explanation explanation) {
//        // convert explanation to BitSet
//        Set<OWLAxiom> S = new HashSet<>(explanation.getAxioms());
//        BitSet mask = toMask(S);
//
//        // if we already know the status of this set -> prune
//        if (map.isKnown(mask)) {
//            return true;
//        }
//
//        // if mask contains a minimal inconsistent subset -> prune
//        //because explanation would not be minimal
//        if (map.hasInconsistentSubset(mask)) {
//            return true;
//        }
//
//        // if mask is contained in a maximal consistent superset -> prune
//        // consistent set is not an explanation
//        if (map.hasConsistentSuperset(mask)) {
//            return true;
//        }
//        //otherwise keep this child
//        return false;
//    }
//
//
//    @Override
//    public int findExplanations(Explanation explanation, boolean extractModel) {
////        //the function works with possible explanations, checks their
////        //consistency with the KB, and marks them as consistent/inconsistent
////        /* VERSION 1
////        Set<OWLAxiom> S = new HashSet<>(explanation.getAxioms()); //set containing axioms from the possible explanation
////
////
////        if(map.isKnown(S)){  //if the consistency is already known, skip the exlanation
////            return 0;
////        }
////
////        boolean consistent =
////                solver.consistencyChecker.checkOntologyConsistencyWithPath(false, true); //check the consistency
////
////        if(consistent){
////            map.markConsistent(S);  //mark the the set of axioms as consistent
////            return 0;
////        }
////        else{
////            map.markInconsistent(S); //mark the set of axioms as inconsistent
////            solver.explanationManager.addPossibleExplanation(explanation); //add the explanation to the set of possible explanations
////            return 1;
////        }*/
////        /* VERSION 2
////        Set<OWLAxiom> S = new HashSet<>(explanation.getAxioms()); // //set containing axioms from the possible explanation
////        long mask = toMask(S); //create mask based on set S
////
////        if(map.isKnown(mask)){  //if the consistency is already known, skip the explanation
////            return 0;
////        }
////
////        if(map.hasConsistentSubset(mask)){ //if S has a consistent subset, mark S as also consistent
////            map.markConsistent(mask);
////            return 0;
////        }
////
////
////        if(map.hasInconsistentSuperset(mask)){ //if S has an inconsistent superset, mark S as also inconsistent
////            map.markInconsistent(mask);
////            return 0;
////        }
////
////        boolean consistent =
////                solver.consistencyChecker.checkOntologyConsistencyWithPath(false, true);
////
////        if(consistent){
////            map.markConsistent(mask);
////        }
////        else{
////            map.markInconsistent(mask);
////
////            solver.explanationManager.addPossibleExplanation(
////                    solver.createExplanationFromAxioms(S)
////            );
////        }
////
////        return 0;*/
////
////        /*
////        Set<OWLAxiom> S = new HashSet<>(explanation.getAxioms()); //set of axioms that form the possible explanation
////        BitSet mask = toMask(S);  //the bitmap representation of S
////
////        //processing one subset of the set of abducibles - marking its consistency and possibly adding it to the possible explanations
////
////        if(map.isKnown(mask)){ //skip the explanation if its status is already known
////            return 0;
////            }
////
////        if(map.hasInconsistentSubset(mask)){ //if the explanation has an inconsistent subset -> mark the explanation as inconsistent (no need to check its consistency)
////            map.markInconsistent(mask);      //and dont add it to the possible explanations because it is not minimal
////            return 0;
////            }
////
////        // check if explanation is consistent with the KB and mark it based on the result
////        boolean consistent = solver.consistencyChecker.checkOntologyConsistencyWithPath(false, true);
////
////
////        if(consistent){ //if consistent -> mark it as consistent
////            map.markConsistent(mask);
////
////        }
////        else{  //if inconsistent -> mark it inconsistent and add it to the possible explanations
////            map.markInconsistent(mask);
////
////            solver.explanationManager.addPossibleExplanation(
////                        solver.createExplanationFromAxioms(S)
////                );
////            }
////
////        return 0;
////         */
//        Set<OWLAxiom> S = new HashSet<>(explanation.getAxioms()); //set of axioms that form the possible explanation
//        BitSet mask = toMask(S); //bitmask representation of S
//
//
//
//        if (map.isKnown(mask)) { //status of S already known, skip it
//            return 0;
//        }
//
//        // pruning using minimal inconsistent subsets
//        // if mask contains an inconsistent subset, the mask (S) is inconsistent
//        if (map.hasInconsistentSubset(mask)) {
//            map.markInconsistent(mask);
//            return 0;
//        }
//
//        // pruning using maximal consistent supersets
//        // if mask is contained in a known consistent superset, the mask (S) is consistent
//        if (map.hasConsistentSuperset(mask)) {
//            map.markConsistent(mask);
//            return 0;
//        }
//
//        // no pruning possible, call the reasoner to check consistency
//        boolean consistent = solver.consistencyChecker
//                .checkOntologyConsistencyWithPath(false, true);
//
//        // store the result (mark S as consistent/inconsistent) and add S to the set of explanations
//        if (consistent) {
//            map.markConsistent(mask);
//            nonEntailing.add(toMask(grow(S)));
//        } else {
//            map.markInconsistent(mask);
//
//            solver.explanationManager.addPossibleExplanation(
//                    solver.createExplanationFromAxioms(S)
//            );
//            // No superset can be a minimal explanation once this set is found.
//            return 1;
//        }
//
//        return 0;
//    }
//
//
//    @Override
//    public boolean shouldCloseNode(int explanationsFound) {
//        return explanationsFound > 0;
//    }
//
////    /*@Override  // old version
////    public void postProcessExplanations() {
////        //System.out.print("\ncalling Marco postProcessExplanations()");
////        //explanationManager.readyExplanationsToProcess();
////        explanationManager.filterToConsistentExplanations();
////        explanationManager.filterToMinimalRelevantExplanations();
////    }*/
//
//    @Override
//    public void postProcessExplanations() {
//        explanationManager.prepareExplanationsToProcess();
//        explanationManager.filterToConsistentExplanations();
//        explanationManager.filterToMinimalRelevantExplanations();
//    }
//
////    /*@Override
////    public void storeAbduciblesIfNeeded(sk.uniba.fmph.dai.cats.algorithms.IAbducibleAxioms abducibles) {
////        numbered = (MapArrayNumberedAxioms) abducibles;
////
////        int i = 1;
////        for(OWLAxiom ax : numbered.getAxioms()){
////            numbered.assignIndex(ax, i++);
////        }
////    }*/
//
//    @Override
//    public void storeAbduciblesIfNeeded(sk.uniba.fmph.dai.cats.algorithms.IAbducibleAxioms abducibles) {
//        numbered = (MapArrayNumberedAxioms) abducibles;
//
//        int i = 1;
//        for(OWLAxiom ax : numbered.getAxioms()){
//            numbered.assignIndex(ax, i++);
//        }
//        nonEntailing.clear();
//        visited.clear();
//    }
//
//
//    BitSet toMask(Set<OWLAxiom> set) {
//        //convert a set to its bitmask representation
//        //used in findExplanations
//
//        BitSet mask = new BitSet();
//
//        for (OWLAxiom ax : set) {
//            int index = numbered.getIndex(ax); // 1-based
//            mask.set(index - 1);               // set the bit at (index-1)
//        }
//
//        return mask;
//    }
//
////    // A known non-entailing set containing p (the largest one), computed if necessary. Null if p entails the observation. */
////    /*BitSet labelFor(BitSet p) {
////        BitSet best = null;
////        for (BitSet m : nonEntailing) {
////            if (isSubset(p, m) && (best == null || m.cardinality() > best.cardinality())) {
////                best = m;
////            }
////        }
////        if (best != null) return best;
////
////        Set<OWLAxiom> s = toAxioms(p);
////        if (!isConsistent(s)) return null;
////        BitSet m = toMask(grow(s));
////        nonEntailing.add(m);
////        return m;
////    }*/
////    //Returns a known non-entailing superset containing p.
////    //If such a set is already known, no grow operation is performed.
////    //Otherwise, p is grown once and the resulting maximal non-entailing set is stored
////    //Returns null if p entails the observation.
//
//    BitSet labelFor(BitSet p) {
//
//        // try to reuse an already known non-entailing superset.
//        BitSet best = null;
//
//        for (BitSet m : nonEntailing) {
//
//            if (isSubset(p, m)) {
//
//                // Prefer the largest known superset.
//                if (best == null || m.cardinality() > best.cardinality()) {
//                    best = m;
//                }
//            }
//        }
//
//        // if we already know a non-entailing superset, then grow() is unnecessary.
//        if (best != null) {
//            return best;
//        }
//
//        // No known region contains p, have to check p itself.
//        Set<OWLAxiom> s = toAxioms(p);
//
//        if (!isConsistent(s)) {
//            // p entails the observation.
//            return null;
//        }
//
//        //  p is consistent and no known region contains it, we perform the  grow operation.
//        BitSet grown = toMask(grow(s));
//
//        // store the newly discovered non-entailing region.
//
//        addNonEntailingRegion(grown);
//
//        return grown;
//    }
//    private void addNonEntailingRegion(BitSet newRegion) {
//
//        // If an existing region already contains the new one,
//        // the new region provides no additional information.
//        for (BitSet existing : nonEntailing) {
//            if (isSubset(newRegion, existing)) {
//                return;
//            }
//        }
//
//        // Remove regions that are completely covered by the new,
//        // larger region.
//        nonEntailing.removeIf(existing ->
//                isSubset(existing, newRegion));
//
//        nonEntailing.add(newRegion);
//    }
//
//
//    //Adds axioms while the set still does not entail the observation
//    private Set<OWLAxiom> grow(Set<OWLAxiom> start) {
//        Set<OWLAxiom> grown = new HashSet<>(start);
//        for (int i = 1; i <= numbered.size(); i++) {
//            OWLAxiom ax = numbered.getAxiomByIndex(i);
//            if (ax == null || grown.contains(ax)) continue;
//            grown.add(ax);
//            if (!isConsistent(grown)) grown.remove(ax);
//        }
//        return grown;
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
//    //true = the set does not entail the observation. Leaves solver.path as it was.
//    private boolean isConsistent(Set<OWLAxiom> candidate) {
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
//
//}


public class MarcoNodeProcessor implements INodeProcessor {

    final AlgorithmSolver solver;
    final SubsetMapManager map;
    private final ExplanationManager explanationManager;
    private MapArrayNumberedAxioms numbered;
    private final List<BitSet> nonEntailing = new ArrayList<>(); // grown sets that do not entail the observation
    final Set<BitSet> visited = new HashSet<>();                  // tree nodes already generated


    public MarcoNodeProcessor(AlgorithmSolver solver){
        this.solver = solver;
        this.map = new SubsetMapManager();;
        explanationManager = solver.explanationManager;
    }

    @Override
    public boolean canCreateRoot(boolean extractModel) {
        return solver.consistencyChecker.checkOntologyConsistency(extractModel);

    }

    @Override
    public boolean shouldPruneBranch(Explanation explanation) {
        // convert explanation to BitSet
        Set<OWLAxiom> S = new HashSet<>(explanation.getAxioms());
        BitSet mask = toMask(S);

        // if we already know the status of this set -> prune
        if (map.isKnown(mask)) {
            return true;
        }

        // if mask contains a minimal inconsistent subset -> prune
        //because explanation would not be minimal
        if (map.hasInconsistentSubset(mask)) {
            return true;
        }

        // if mask is contained in a maximal consistent superset -> prune
        // consistent set is not an explanation
        if (map.hasConsistentSuperset(mask)) {
            return true;
        }
        //otherwise keep this child
        return false;
    }


    @Override
    public int findExplanations(Explanation explanation, boolean extractModel) {
        Set<OWLAxiom> S = new HashSet<>(explanation.getAxioms());//set of axioms that form the possible explanation
        BitSet mask = toMask(S); //bitmask representation of S
        EventPublisher.publishGenericEvent(solver, EventType.MARCO_SET_PROCESSED);
        //System.out.println("findExplanations: " );
        //System.out.println("Current set: " + StringFactory.getRepresentation(S));
        //System.out.println("Tree level: " + solver.currentDepth);
        //System.out.println("Node depth: " + explanation.getDepth());
        //System.out.println("=================================================================");

        if (map.isKnown(mask)) { //status of S already known, skip it
            return 0;
        }

        // pruning using minimal inconsistent subsets
        // if mask contains an inconsistent subset, the mask (S) is inconsistent
        if (map.hasInconsistentSubset(mask)) {
            map.markInconsistent(mask);
            EventPublisher.publishGenericEvent(solver, EventType.MARCO_SET_INCONSISTENT);
            return 0;
        }

        // pruning using maximal consistent supersets
        // if mask is contained in a known consistent superset, the mask (S) is consistent
        if (map.hasConsistentSuperset(mask)) {
            map.markConsistent(mask);
            EventPublisher.publishGenericEvent(solver, EventType.MARCO_SET_CONSISTENT);
            return 0;
        }

        // no pruning possible, call the reasoner to check consistency
        boolean consistent = solver.consistencyChecker
                .checkOntologyConsistencyWithPath(false, true);

        // store the result (mark S as consistent/inconsistent) and add S to the set of explanations
        if (consistent) {
            map.markConsistent(mask);
            EventPublisher.publishGenericEvent(solver, EventType.MARCO_SET_CONSISTENT);
            nonEntailing.add(toMask(grow(S)));
        } else {
            map.markInconsistent(mask);
            EventPublisher.publishGenericEvent(solver, EventType.MARCO_SET_INCONSISTENT);

            solver.explanationManager.addPossibleExplanation(
                    solver.createExplanationFromAxioms(S)
            );
            // No superset can be a minimal explanation once this set is found.
            return 1;
        }

        return 0;
    }


    @Override
    public boolean shouldCloseNode(int explanationsFound) {
        return explanationsFound > 0;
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
        for(OWLAxiom ax : numbered.getAxioms()){
            numbered.assignIndex(ax, i++);
        }
        nonEntailing.clear();
        visited.clear();
    }


    BitSet toMask(Set<OWLAxiom> set) {
        //convert a set to its bitmask representation
        //used in findExplanations

        BitSet mask = new BitSet();

        for (OWLAxiom ax : set) {
            int index = numbered.getIndex(ax); // 1-based
            mask.set(index - 1);               // set the bit at (index-1)
        }

        return mask;
    }


    //Returns a known non-entailing superset containing p.
    //If such a set is already known, no grow operation is performed.
    //Otherwise, p is grown once and the resulting maximal non-entailing set is stored
    //Returns null if p entails the observation.

    BitSet labelFor(BitSet p) {

        // try to reuse an already known non-entailing superset
        BitSet best = null;

        for (BitSet m : nonEntailing) {

            if (isSubset(p, m)) {

                // Prefer the largest known superset.
                if (best == null || m.cardinality() > best.cardinality()) {
                    best = m;
                }
            }
        }

        // if we already know a non-entailing superset, dont perform grow()
        if (best != null) {
            return best;
        }

        // No known region contains p, have to check p itself.
        Set<OWLAxiom> s = toAxioms(p);

        if (!isConsistent(s)) {
            // p entails the observation.
            return null;
        }

        //  p is consistent and no known region contains it, perform the grow operation.
        BitSet grown = toMask(grow(s));

        // store the newly discovered non-entailing region

        addNonEntailingRegion(grown);

        return grown;
    }
    private void addNonEntailingRegion(BitSet newRegion) {

        // If an existing region already contains the new one,
        // the new region provides no additional information.
        for (BitSet existing : nonEntailing) {
            if (isSubset(newRegion, existing)) {
                return;
            }
        }

        // Remove regions that are completely covered by the new, larger region.
        nonEntailing.removeIf(existing ->
                isSubset(existing, newRegion));

        nonEntailing.add(newRegion);
    }


    //Adds axioms while the set still does not entail the observation
    private Set<OWLAxiom> grow(Set<OWLAxiom> start) {
        EventPublisher.publishGenericEvent(solver, EventType.MARCO_GROW_CALL);
        Set<OWLAxiom> grown = new HashSet<>(start);
        //System.out.println("grow start: " );
        //System.out.println("Current set: " + StringFactory.getRepresentation(grown));
        //System.out.println("Tree level: " + solver.currentDepth);
        for (int i = 1; i <= numbered.size(); i++) {
            OWLAxiom ax = numbered.getAxiomByIndex(i);
            if (ax == null || grown.contains(ax)) continue;
            grown.add(ax);
            if (!isConsistent(grown)) grown.remove(ax);
        }
        //System.out.println("grow end: " );
        //System.out.println("Current set: " + StringFactory.getRepresentation(grown));
        //System.out.println("Tree level: " + solver.currentDepth);
        //System.out.println("=================================================================");
        return grown;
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

    //true = the set does not entail the observation. Leaves solver.path as it was.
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

}

//potential problems:
// visited stores all visited sets as bitsets - potentially enormous
// grow tries adding axioms one by one and calls reasoner - slow and too many reasoner calls
// in getNextChild : ArrayList.remove(0) not effective, must shift remaining items
//