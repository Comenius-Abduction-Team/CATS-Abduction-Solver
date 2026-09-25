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
import java.util.Set;

/** Tree of excluded axioms, yielding candidate explanations from large to small. */
public class MarcoTreeBuilderReverseOrder implements ITreeBuilder {

    private final MarcoNodeProcessor nodeProcessor;
    private final Queue<TreeNode> queue = new ArrayDeque<>();

    private List<OWLAxiom> allAbducibles;
    private MapArrayNumberedAxioms numberedAbducibles;
    private ArrayDeque<OWLAxiom> iteratedChildren;

    public MarcoTreeBuilderReverseOrder(AlgorithmSolver solver, MarcoNodeProcessor nodeProcessor) {
        this.nodeProcessor = nodeProcessor;
    }

    @Override
    public IAbducibleAxioms createAbducibles(TransformedAbducibles abducibles) {
        numberedAbducibles = new MapArrayNumberedAxioms(abducibles);
        allAbducibles = new ArrayList<>(abducibles.abducibleAxioms);

        int index = 1;
        for (OWLAxiom axiom : allAbducibles) {
            numberedAbducibles.assignIndex(axiom, index++);
        }
        return numberedAbducibles;
    }

    @Override
    public TreeNode createRoot() {
        TreeNode root = new TreeNode();
        root.path = new ArrayList<>(); // excluded axioms
        root.depth = TreeNode.DEFAULT_DEPTH;
        return root;
    }

    @Override
    public TreeNode createChildNode(TreeNode parent, Explanation label) {
        TreeNode child = new TreeNode();
        child.path = new ArrayList<>(parent.path);
        child.path.add(label.lastAxiom); // add one more excluded axiom
        child.depth = parent.depth + 1;
        return child;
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

    @Override
    public boolean startIteratingNodeChildren(TreeNode node) {
        iteratedChildren = new ArrayDeque<>();

        int largestExcludedIndex = 0;
        for (OWLAxiom axiom : node.path) {
            largestExcludedIndex = Math.max(largestExcludedIndex, numberedAbducibles.getIndex(axiom));
        }

        // This canonical ordering visits every excluded set exactly once.
        for (int index = numberedAbducibles.size(); index > largestExcludedIndex; index--) {
            OWLAxiom excludedAxiom = numberedAbducibles.getAxiomByIndex(index);
            if (excludedAxiom == null) {
                continue;
            }

            Set<OWLAxiom> candidate = new HashSet<>(allAbducibles);
            candidate.removeAll(node.path);
            candidate.remove(excludedAxiom);
            BitSet candidateMask = nodeProcessor.toMask(candidate);

            if (nodeProcessor.map.isKnown(candidateMask)) {
                continue;
            }
            // A candidate containing a known minimal explanation cannot be
            // minimal.  This prunes only its non-minimal branch.
            if (nodeProcessor.map.hasInconsistentSubset(candidateMask)) {
                continue;
            }
            // A known consistent superset proves this (smaller) candidate
            // consistent, so no explanation can occur below this child.
            if (nodeProcessor.map.hasConsistentSuperset(candidateMask)) {
                continue;
            }

            iteratedChildren.addLast(excludedAxiom);
        }
        return true;
    }

    @Override
    public boolean noChildrenLeft() {
        return iteratedChildren.isEmpty();
    }

    @Override
    public OWLAxiom getNextChild() {
        return iteratedChildren.removeFirst();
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
    public void resetLevel() {
        // The solver calls this whenever it changes depth.  The queue contains
        // nodes for the next depth and must not be cleared here.
    }
}
