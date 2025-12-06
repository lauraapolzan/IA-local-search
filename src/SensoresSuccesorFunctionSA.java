import aima.search.framework.SuccessorFunction;
import aima.search.framework.Successor;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SensoresSuccesorFunctionSA implements SuccessorFunction {

    @Override
    public List<Successor> getSuccessors(Object state) {
        List<Successor> sucesores = new ArrayList<>();
        SensoresBoard board = (SensoresBoard) state;
        Random random = new Random();

        int numSensores = board.getSensores().size();
        int numNodos = numSensores + board.getCentros().size();

        SensoresBoard nuevoEstado = board.copiar();
        String accion = "";

        if (random.nextBoolean()) { 

            // cambiar conexión
            int idSensor = random.nextInt(numSensores);
            int idDestino;
            do {
                idDestino = random.nextInt(numNodos);
            } while (idDestino == idSensor || board.getGrafo().get(idSensor) == idDestino);

            if (nuevoEstado.cambiarConexion(idSensor, idDestino)) {
                accion = "Cambiar conexión de Sensor " + idSensor + " a " + idDestino;
            }
        } else {
            // intercambiar conexiones
            int idA = random.nextInt(numSensores);
            int idC;
            do {
                idC = random.nextInt(numSensores);
            } while (idA == idC);

            if (nuevoEstado.intercambiarConexiones(idA, idC)) {
                accion = "Intercambiar conexión entre " + idA + " y " + idC;
            }
        }

        if (!accion.isEmpty()) {
            sucesores.add(new Successor(accion, nuevoEstado));
        }
        return sucesores;
    }
}