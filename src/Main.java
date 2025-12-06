import IA.Red.Sensor;
import IA.Red.Centro;
import IA.Red.Sensores;
import IA.Red.CentrosDatos;
import aima.basic.*;
import aima.search.framework.Search;
import aima.search.framework.SearchAgent;
import aima.search.framework.Problem;
import aima.search.informed.HillClimbingSearch;
import aima.search.informed.SimulatedAnnealingSearch;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.ArrayList;
import aima.util.Pair;

public class Main {
    public static void main(String[] args) throws Exception {

    //Configuración sensores y centros:

    int numSensores = 100;
    int numCentros = 4; 
    int semillaSensores = 4321;
    int semillaCentros = 1234;
    
    Sensores sensores = new Sensores(numSensores, semillaSensores);
    CentrosDatos centrosDatos = new CentrosDatos(numCentros, semillaCentros);
    
    SensoresBoard estadoInicial = new SensoresBoard(new ArrayList<>(sensores), new ArrayList<>(centrosDatos), 1);   // El último parámetro, el '1', indica el estado inicial:
                                                                                                                    // Random : 0
                                                                                                                    // Greedy : 1

    // ------------------------- Configurar el problema para Hill Climbing -------------------------

    Problem problemHC = new Problem(
        estadoInicial,
        new SensoresSuccesorFunction(),
        new SensoresGoalTest(),
        new SensoresHeuristicFunction()
    );

    long inicioHC = System.currentTimeMillis();
    Search algoritmoHC = new HillClimbingSearch();
    SearchAgent agentHC = new SearchAgent(problemHC, algoritmoHC);
    long finHC = System.currentTimeMillis();
    SensoresBoard estadoFinalHC = (SensoresBoard) algoritmoHC.getGoalState();

    System.out.println();
    System.out.println("===== RESULTADOS DEL EXPERIMENTO HILL CLIMBING=====");
    analizarResultados(agentHC, inicioHC, finHC, estadoFinalHC);
    
    // ---------------------- Configurar el problema para Simulated Annealing ----------------------

    Problem problemSA = new Problem(
        estadoInicial,
        new SensoresSuccesorFunctionSA(),
        new SensoresGoalTest(),
        new SensoresHeuristicFunction()
    );

    // Parámetros del Simulated Annealing:

    int steps = 60000;
    int stiter = 100;
    double k = 125.0;
    double lambda = 0.0001;

    long inicioSA = System.currentTimeMillis();
    Search algoritmoSA = new SimulatedAnnealingSearch(steps, stiter, (int)k, lambda);
    SearchAgent agentSA = new SearchAgent(problemSA, algoritmoSA);
    long finSA = System.currentTimeMillis();
    SensoresBoard estadoFinalSA = (SensoresBoard) algoritmoSA.getGoalState();

    System.out.println();
    System.out.println("===== RESULTADOS DEL EXPERIMENTO SIMULATED ANNEALING=====");
    analizarResultados(agentSA, inicioSA, finSA, estadoFinalSA); 

    System.out.println();
    }

    //  Función para analizar los resultados del experimento
    private static void analizarResultados(SearchAgent agent, long tiempoInicio, long tiempoFin, SensoresBoard estadoFinal) {

        long tiempoTotal = tiempoFin - tiempoInicio;
        System.out.println("Tiempo de ejecución: " + tiempoTotal + " ms");
        
        double heuristica2 = estadoFinal.heuristicValue();
        System.out.println("Coste heuristico: " + heuristica2);

        double coste = estadoFinal.heuristicCostValue(true);
        System.out.println("Coste de la red: " + coste);

        double heuristic3 = estadoFinal.heuristicDataLoss();
        System.out.println("Datos perdidos: " + heuristic3);

    }
}