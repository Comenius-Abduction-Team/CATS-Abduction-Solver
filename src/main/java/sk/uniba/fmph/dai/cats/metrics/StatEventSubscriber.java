package sk.uniba.fmph.dai.cats.metrics;

import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolver;
import sk.uniba.fmph.dai.cats.events.*;

public class StatEventSubscriber implements IEventSubscriber {

    private final AlgorithmSolver solver;
    private int level = 0;

    public StatEventSubscriber(AlgorithmSolver solver) {
        this.solver = solver;
    }

    @Override
    public void processEvent(Event event) {

        EventType type = event.getEventType();

        switch (type){
            case MAX_DEPTH_REACHED:
                solver.message = "max depth";
                break;
            case PROCESSING_NODE:
                trackProcessedNode(solver, (NodeEvent)event);
                break;
            case CHILDLESS_NODE:
                solver.currentLevel.childlessNodes += 1;
                break;
            case NODE_CREATED:
                solver.currentLevel.createdNodes += 1;
                break;
            case NODE_CREATED:
                solver.currentLevel.createdNodes += 1;
                break;
            case EDGE_CREATED:
                solver.currentLevel.createdEdges += 1;
                break;

            case INVALID_PATH:
                solver.currentLevel.invalidPaths += 1;
                break;

            case EDGE_PRUNED:
            case NONMINIMAL_PATH:
                solver.currentLevel.prunedEdges += 1;
                break;

            case EXPLANATION_EDGE:
                solver.currentLevel.explanationEdges += 1;
                break;

            case IRELEVANT_EXPLANATION:
            case INCONSISTENT_EXPLANATION:
            case NONMINIMAL_EXPLANATION:
                solver.currentLevel.filteredExplanations += 1;
                break;

            case POSSIBLE_EXPLANATION:
                solver.currentLevel.possibleExplanations += 1;
                break;

            case MODEL_REUSE:
                solver.currentLevel.reusedModels += 1;
                break;
            case MODEL_EXTRACTION:
                solver.currentLevel.modelExtractions += 1;
                break;
            case MODEL_STORED:
                solver.currentLevel.storedModels += 1;
                break;

            case LEVEL_FINISHED:
                level += 1;
                if( level == 3) {
                    solver.metrics.changeTimeout();
                    //solver.metrics.writeMemory();
                }
            case TREE_FINISHED:
                solver.currentLevel.memory = solver.metrics.measureAverageMemory();
                solver.currentLevel.finish = solver.metrics.getRunningTime();
                solver.currentLevel.memoryPeak = solver.metrics.getPeakMemory();
                solver.metrics.clearMemory();
                break;

            case LEVEL_STARTED:
                Level newLevel = solver.stats.getNewLevelStats(solver.currentDepth);
                solver.currentLevel = newLevel;
                newLevel.start = solver.metrics.getRunningTime();
                break;

            case MXP_CALL:
                solver.currentLevel.mxpCalls++;
                break;
            case QXP_CALL:
                solver.currentLevel.qxpCalls++;
                break;

            case CONSISTENCY_CHECK:
                solver.currentLevel.consistencyChecks += 1;
                break;

            case MERGING_NODE:
                solver.currentLevel.mergedNodes += 1;
                break;
            case DELETED_PROCESSED_NODE:
                solver.currentLevel.deletedProcessed += 1;
                break;
            case DELETED_UNPROCESSED_NODE:
                solver.currentLevel.deletedUnprocessed += 1;
                break;
            case MARCO_SET_PROCESSED:
                solver.currentLevel.marcoProcessedSets++;
                break;
            case MARCO_SET_CONSISTENT:
                solver.currentLevel.marcoConsistentSets++;
                break;
            case MARCO_SET_INCONSISTENT:
                solver.currentLevel.marcoInconsistentSets++;
                break;
            case MARCO_SHRINK_CALL:
                solver.currentLevel.marcoShrinkCalls++;
                break;
            case MARCO_GROW_CALL:
                solver.currentLevel.marcoGrowCalls++;

            case MERGING_NODE:
                solver.currentLevel.mergedNodes += 1;
                break;
            case DELETED_PROCESSED_NODE:
                solver.currentLevel.deletedProcessed += 1;
                break;
            case DELETED_UNPROCESSED_NODE:
                solver.currentLevel.deletedUnprocessed += 1;
                break;
        }

    }

    private void trackProcessedNode(AlgorithmSolver solver, NodeEvent event){
        if (!event.node.processed) {
            solver.currentLevel.processedNodes += 1;
        } else {
            solver.currentLevel.repeatedProcessing += 1;
        }
    }
}
