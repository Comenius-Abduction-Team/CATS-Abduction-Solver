package sk.uniba.fmph.dai.cats.metrics;

import sk.uniba.fmph.dai.cats.common.StringFactory;

import java.util.ArrayList;
import java.util.List;

public class TreeStats {

    public List<Level> levels = new ArrayList<>();

    private Level currentLevel;
    private final Level filteringLevel = new Level(-1);

    public Level getCurrentLevelStats(){
        return currentLevel;
    }

    public Level getFilteringStats(){
        return filteringLevel;
    }

    public Level getLevelStats(int level){
        if (levels.size() > level){
            currentLevel = levels.get(level);
            return currentLevel;
        }
        currentLevel = new Level(level);
        levels.add(currentLevel);
        return currentLevel;
    }

    public Level getNewLevelStats(int level){
        currentLevel = new Level(level);
        levels.add(currentLevel);
        return currentLevel;
    }

    public Level getLevelStatsNoSetting(int level){
        if (levels.size() > level){
            return levels.get(level);
        }
        Level levelStats = new Level(level);
        levels.add(levelStats);
        return levelStats;
    }

    public int getTotalNodeCount(){
        int result = 0;
        for (Level level: levels){
            result += level.createdNodes;
        }
        return result;
    }

    public int getTotalPrunedCount(){
        int result = 0;
        for (Level level: levels){
            result += level.prunedEdges;
        }
        return result;
    }

    @Override
    public String toString() {
        return "TreeStats{" +
                "levels\n=" + levels +
                '}';
    }

    public static String getCsvHeader(boolean addCommas){
        return StringFactory.buildCsvRow(addCommas,
                "level",
                "processed nodes",
                "childless nodes",
                "(RCT) repeated node processing",
                "(RCT/HS-DAG) deleted processed nodes",
                "created edges",
                "invalid paths",
                "pruned edges",
                "(HS-DAG) merged nodes",
                "explanation edges",
                "created nodes",
                "(RCT/HS-DAG) deleted created nodes",
                "reused models",
                "model extractions",
                "newly stored models",
                "consistency checks",
                "QXP calls",
                "MXP calls",
                "(HST) largest unassigned index",
                "possible explanations",
                "filtered explanations",
                "final explanations",
                "average memory",
                "memory peak",
                "start time",
                "finish time",
                "duration",
                "first explanation time",
                "last explanation time",
                //"message",
                //"error",
                //"error message",
                //"explanations"
                "MARCO processed sets",
                "MARCO consistent sets",
                "MARCO inconsistent sets",
                "MARCO shrink calls",
                "MARCO grow calls",
                "message",
                "error",
                "error message",
                "explanations"
        );
    }

    public String buildCsvTable(){

        StringBuilder builder = new StringBuilder();
        builder.append(getCsvHeader(false));
        builder.append('\n');

        for (Level level : levels){
            buildCsvRow(builder, level);
        }

        builder.append("f;");
        filteringLevel.buildCsvRow(builder, false);

        return builder.toString();
    }

    public void buildCsvRow(StringBuilder builder, Level level){

        builder.append(level.depth);
        builder.append(';');
        level.buildCsvRow(builder, false);
        builder.append(';');
        builder.append(StringFactory.getExplanationsRepresentation(level.finalExplanations));
        builder.append('\n');

    }
}
