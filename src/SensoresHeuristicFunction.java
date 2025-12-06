import aima.search.framework.HeuristicFunction;

public class SensoresHeuristicFunction implements HeuristicFunction {

    public double getHeuristicValue(Object state){
        SensoresBoard board = (SensoresBoard) state;
        return board.heuristicValue();
    }
}
