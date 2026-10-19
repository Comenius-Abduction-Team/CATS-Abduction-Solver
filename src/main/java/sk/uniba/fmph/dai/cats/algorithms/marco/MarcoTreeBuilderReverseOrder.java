//package sk.uniba.fmph.dai.cats.algorithms.marco;
//
//import org.semanticweb.owlapi.model.OWLAxiom;
//import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolver;
//import sk.uniba.fmph.dai.cats.algorithms.IAbducibleAxioms;
//import sk.uniba.fmph.dai.cats.algorithms.ITreeBuilder;
//import sk.uniba.fmph.dai.cats.algorithms.TransformedAbducibles;
//import sk.uniba.fmph.dai.cats.algorithms.TreeNode;
//import sk.uniba.fmph.dai.cats.algorithms.hst.MapArrayNumberedAxioms;
//import sk.uniba.fmph.dai.cats.data.Explanation;
//
//import java.util.ArrayDeque;
//import java.util.ArrayList;
//import java.util.BitSet;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Queue;
//import java.util.Set;
//
///** Tree of excluded axioms, yielding candidate explanations from large to small. */
//public class MarcoTreeBuilderReverseOrder implements ITreeBuilder {
//
//    private final MarcoNodeProcessor nodeProcessor;
//    private final Queue<TreeNode> queue = new ArrayDeque<>();
//
//    private List<OWLAxiom> allAbducibles;
//    private MapArrayNumberedAxioms numberedAbducibles;
//    private ArrayDeque<OWLAxiom> iteratedChildren;
//
//    public MarcoTreeBuilderReverseOrder(AlgorithmSolver solver, MarcoNodeProcessor nodeProcessor) {
//        this.nodeProcessor = nodeProcessor;
//    }
//
//    @Override
//    public IAbducibleAxioms createAbducibles(TransformedAbducibles abducibles) {
//        numberedAbducibles = new MapArrayNumberedAxioms(abducibles);
//        allAbducibles = new ArrayList<>(abducibles.abducibleAxioms);
//
//        int index = 1;
//        for (OWLAxiom axiom : allAbducibles) {
//            numberedAbducibles.assignIndex(axiom, index++);
//        }
//        return numberedAbducibles;
//    }
//
//    @Override
//    public TreeNode createRoot() {
//        TreeNode root = new TreeNode();
//        root.path = new ArrayList<>(); // excluded axioms
//        root.depth = TreeNode.DEFAULT_DEPTH;
//        return root;
//    }
//
//    @Override
//    public TreeNode createChildNode(TreeNode parent, Explanation label) {
//        TreeNode child = new TreeNode();
//        child.path = new ArrayList<>(parent.path);
//        child.path.add(label.lastAxiom); // add one more excluded axiom
//        child.depth = parent.depth + 1;
//        return child;
//    }
//
//    @Override
//    public void addNodeToTree(TreeNode node) {
//        queue.add(node);
//    }
//
//    @Override
//    public boolean isTreeClosed() {
//        return queue.isEmpty();
//    }
//
//    @Override
//    public TreeNode getNextNodeFromTree() {
//        return queue.poll();
//    }
//
//    @Override
//    public boolean startIteratingNodeChildren(TreeNode node) {
//        iteratedChildren = new ArrayDeque<>();
//
//        int largestExcludedIndex = 0;
//        for (OWLAxiom axiom : node.path) {
//            largestExcludedIndex = Math.max(largestExcludedIndex, numberedAbducibles.getIndex(axiom));
//        }
//
//        // This canonical ordering visits every excluded set exactly once.
//        for (int index = numberedAbducibles.size(); index > largestExcludedIndex; index--) {
//            OWLAxiom excludedAxiom = numberedAbducibles.getAxiomByIndex(index);
//            if (excludedAxiom == null) {
//                continue;
//            }
//
//            Set<OWLAxiom> candidate = new HashSet<>(allAbducibles);
//            candidate.removeAll(node.path);
//            candidate.remove(excludedAxiom);
//            BitSet candidateMask = nodeProcessor.toMask(candidate);
//
//            if (nodeProcessor.map.isKnown(candidateMask)) {
//                continue;
//            }
//            // A candidate containing a known minimal explanation cannot be
//            // minimal.  This prunes only its non-minimal branch.
//            //if (nodeProcessor.map.hasInconsistentSubset(candidateMask)) {
//            //    continue;
//            //}
//            // A known consistent superset proves this (smaller) candidate
//            // consistent, so no explanation can occur below this child.
//            if (nodeProcessor.map.hasConsistentSuperset(candidateMask)) {
//                continue;
//            }
//
//            iteratedChildren.addLast(excludedAxiom);
//        }
//        return true;
//    }
//
////    @Override
////    public boolean startIteratingNodeChildren(TreeNode node) {
////
////            iteratedChildren = new ArrayDeque<>();
////            // Only the root gets one dummy child so the solver calls findExplanations once.
////            // The whole MARCO search runs inside the processor, which ignores the label.
////            if (node.path.isEmpty() && !allAbducibles.isEmpty()) {
////                iteratedChildren.addLast(allAbducibles.get(0));
////            }
////            return true;
////
////    }
//
//    @Override
//    public boolean noChildrenLeft() {
//        return iteratedChildren.isEmpty();
//    }
//
//    @Override
//    public OWLAxiom getNextChild() {
//        return iteratedChildren.removeFirst();
//    }
//
//    @Override
//    public boolean shouldPruneChildBranch(TreeNode node, Explanation explanation) {
//        return false;
//    }
//
//    @Override
//    public boolean shouldExtractModel() {
//        return false;
//    }
//
//    @Override
//    public void resetLevel() {
//        // The solver calls this whenever it changes depth.  The queue contains
//        // nodes for the next depth and must not be cleared here.
//    }
//}
package sk.uniba.fmph.dai.cats.algorithms.marco;

import org.semanticweb.owlapi.model.OWLAxiom;
import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolver;
import sk.uniba.fmph.dai.cats.algorithms.IAbducibleAxioms;
import sk.uniba.fmph.dai.cats.algorithms.ITreeBuilder;
import sk.uniba.fmph.dai.cats.algorithms.TransformedAbducibles;
import sk.uniba.fmph.dai.cats.algorithms.TreeNode;
import sk.uniba.fmph.dai.cats.algorithms.hst.MapArrayNumberedAxioms;
import sk.uniba.fmph.dai.cats.data.Explanation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;

/**
 * Reverse (top-down) MARCO tree.
 *
 * node.path holds the axioms REMOVED from the full abducible set.
 * The root removes nothing (= the biggest set); each level removes one more axiom.
 * Breadth-first order means candidate sets are visited from the biggest to the smallest.
 */
public class MarcoTreeBuilderReverseOrder implements ITreeBuilder {

    final AlgorithmSolver solver;
    final Queue<TreeNode> queue = new ArrayDeque<>();

    TreeNode parentNode;
    List<OWLAxiom> iteratedChildren;
    final MarcoNodeProcessorReverseOrder nodeProcessor;

    private MapArrayNumberedAxioms numberedAbducibles;

    public MarcoTreeBuilderReverseOrder(AlgorithmSolver solver, MarcoNodeProcessorReverseOrder nodeProcessor) {
        this.solver = solver;
        this.nodeProcessor = nodeProcessor;
    }

    @Override
    public IAbducibleAxioms createAbducibles(TransformedAbducibles abducibles) {
        numberedAbducibles = new MapArrayNumberedAxioms(abducibles);

        int index = 1;
        for (OWLAxiom ax : abducibles.abducibleAxioms) {
            numberedAbducibles.assignIndex(ax, index++);
        }
        return numberedAbducibles;
    }

    @Override
    public boolean shouldPruneChildBranch(TreeNode node, Explanation explanation) {
        return false;
    }

    @Override
    public boolean shouldExtractModel() {
        return false;
    }

    @Override
    public TreeNode createRoot() {
        TreeNode root = new TreeNode();
        root.path = new ArrayList<>();      // nothing removed -> candidate = all abducibles
        root.depth = TreeNode.DEFAULT_DEPTH;
        return root;
    }

    @Override
    public TreeNode createChildNode(TreeNode parent, Explanation label) {
        TreeNode node = new TreeNode();
        node.path = new ArrayList<>(label.getAxioms());   // removed axioms
        node.depth = parent.depth + 1;
        return node;
    }

    @Override
    public void addNodeToTree(TreeNode node) {
        queue.add(node);
    }

    @Override
    public boolean isTreeClosed() {
        return queue.isEmpty();
    }

    @Override
    public TreeNode getNextNodeFromTree() {
        return queue.poll();
    }

    /**
     * Children of a node: remove one more axiom e from the candidate, for every e in a
     * minimal explanation E contained in the candidate. Any other explanation inside the
     * candidate cannot contain all of E, so it is reachable through one of these children.
     */
    @Override
    public boolean startIteratingNodeChildren(TreeNode node) {
        parentNode = node;
        iteratedChildren = new ArrayList<>();

        BitSet removed = nodeProcessor.toMask(new HashSet<>(node.path));
        BitSet minimal = nodeProcessor.consumeAnalysis(removed);

        if (minimal == null) {
            return true;                       // candidate does not entail: no children
        }

        for (int i = minimal.nextSetBit(0); i >= 0; i = minimal.nextSetBit(i + 1)) {
            OWLAxiom ax = numberedAbducibles.getAxiomByIndex(i + 1);
            if (ax == null) continue;

            BitSet child = (BitSet) removed.clone();
            child.set(i);

            // the remaining candidate cannot contain an explanation
            if (nodeProcessor.isInsideNonEntailing(nodeProcessor.complement(child))) continue;
            // already generated via another parent
            if (!nodeProcessor.visited.add(child)) continue;

            iteratedChildren.add(ax);
        }
        return true;
    }

    @Override
    public boolean noChildrenLeft() {
        return iteratedChildren.isEmpty();
    }

    @Override
    public OWLAxiom getNextChild() {
        return iteratedChildren.remove(0);
    }

    @Override
    public void resetLevel() {}
}