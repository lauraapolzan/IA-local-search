import aima.search.framework.Successor;
import aima.search.framework.SuccessorFunction;
import aima.util.Pair;
import java.util.ArrayList;
import java.util.List;
import aima.util.Pair;
import java.util.Collection;
import IA.Red.Sensor;


public class SensoresSuccesorFunction implements SuccessorFunction {

    @Override
    public List<Successor> getSuccessors(Object state) {
        List<Successor> sucesores = new ArrayList<>();
        SensoresBoard board = (SensoresBoard) state;

        int numSensores = board.getSensores().size();
        int numNodos = numSensores + board.getCentros().size();

        // cambiar conexión
        for (int idSensor = 0; idSensor < numSensores; idSensor++) {
            for (int idDestino = 0; idDestino < numNodos; idDestino++) {
                if (idDestino != idSensor) {
                    SensoresBoard nuevoEstado = board.copiar();

                    if (nuevoEstado.cambiarConexion(idSensor, idDestino)) {
                        String accion = "Cambiar conexión de Sensor " + idSensor + " a " + idDestino;
                        sucesores.add(new Successor(accion, nuevoEstado));
                    }
                }
            }
        }
        
        // intercambiar conexiones
        for(int idA = 0; idA < numSensores; idA++) {
            for(int idC = 0; idC < numSensores; idC++) {
                SensoresBoard nuevoEstado = board.copiar();
                if (nuevoEstado.intercambiarConexiones(idA, idC)) {
                    String accion = "Intercambiar conexión de Sensor " + idA + " con sensor " + idC;
                    sucesores.add(new Successor(accion, nuevoEstado));
                }
            }
        }
        
        return sucesores;
        
    }
}
