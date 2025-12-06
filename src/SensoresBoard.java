import IA.Red.Sensor;
import IA.Red.Centro;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Random;
import aima.util.Pair;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Queue;

public class SensoresBoard {
    private ArrayList<Sensor> sensores;
    private ArrayList<Centro> centros;
    private ArrayList<Integer> grafo; 
    private ArrayList<Integer> conexiones;
    private ArrayList<Double> datosRecibidos;
    
    private Random random;

    public ArrayList<Sensor> getSensores() {
        return sensores;
    }

    public ArrayList<Centro> getCentros() {
        return centros;
    }

    public ArrayList<Integer> getGrafo() {
        return grafo;
    }

    //modo = 0 se genera una solución random
    //modo = 1 se genera una solucion greedy
    public SensoresBoard(ArrayList<Sensor> sensores, ArrayList<Centro> centros, int modo) {
        this.sensores = sensores;
        this.centros = centros;
        this.grafo = new ArrayList<>();
        this.conexiones = new ArrayList<>();
        this.datosRecibidos = new ArrayList<>();
        this.random = new Random();

        for(int i=0; i< sensores.size() + centros.size(); i++){
            conexiones.add(0);
            datosRecibidos.add(0.0);
        }
        for(int i=0; i< sensores.size() + centros.size(); i++){
            grafo.add(-1);
        }

        if (modo == 0) generarSolucionRandom();
        else if(modo == 1) generarSolucionGreedy();
    }
    
    public SensoresBoard copiar() {
        SensoresBoard copia = new SensoresBoard(new ArrayList<>(this.sensores), new ArrayList<>(this.centros), -1);

        copia.grafo = new ArrayList<>(this.grafo);
        copia.conexiones = new ArrayList<>(this.conexiones);
        copia.datosRecibidos = new ArrayList<>(this.datosRecibidos);
        copia.random = new Random(this.random.nextInt());

        return copia;
    }

    private boolean esSensor(int nodo) {
        return nodo < sensores.size();
    }

    private Object obtenerDestino(int idDestino) {
        return esSensor(idDestino) ? 
            sensores.get(idDestino) : 
            centros.get(idDestino - sensores.size());
    }

    private double calcularVolumenTransmitido(Sensor origen, double datos) {
        double capacidad = origen.getCapacidad();
        
        if (datos == 0) return capacidad;
        if (datos >= capacidad * 2) {
            return capacidad * 3;
        }

        return datos + capacidad;
    }
    
    private void generarSolucionRandom() {
        for (Sensor sensor : sensores) {
            int idSensor = sensores.indexOf(sensor);

            ArrayList<Integer> destinosValidos = new ArrayList<>();

            // Generar todos los destinos posibles (sensores y centros)
            for (int i = 0; i < sensores.size() + centros.size(); i++) {
                if (i == idSensor) continue;

                if (!esSensor(i)) {
                    if (conexiones.get(i) < 25) destinosValidos.add(i);
                }
                else {
                    if (conexiones.get(i) < 3) destinosValidos.add(i);
                }
            }

            Collections.shuffle(destinosValidos);

            for (int idDestino : destinosValidos) {
                if (esSensor(idDestino)) {  // El destino es un sensor (ver si hay ciclos)
                    if (!hayCiclo(idSensor, idDestino)) {
                        grafo.set(idSensor, idDestino);
                        conexiones.set(idDestino, conexiones.get(idDestino) + 1);
                        break;
                    }
                }
                else {
                    grafo.set(idSensor, idDestino);
                    conexiones.set(idDestino, conexiones.get(idDestino) + 1);
                    break;
                }
            }
        }
    }

    private void generarSolucionGreedy() {
        for (Sensor sensor : sensores) {
            int idSensor = sensores.indexOf(sensor);
            int mejorDestino = -1;
            double menorDistancia = Double.MAX_VALUE;
    
            // Buscar el centro más cercano
            for (Centro centro : centros) {
                int idCentro = sensores.size() + centros.indexOf(centro);
    
                if (conexiones.get(idCentro) < 25) {
                    double distancia = calcularDistancia(sensor, centro);
                    if (distancia < menorDistancia) {
                        menorDistancia = distancia;
                        mejorDestino = idCentro;
                    }
                }
            }
    
            // Buscar el sensor más cercano
            for (Sensor otro : sensores) {
                if (!sensor.equals(otro)) { 
                    int idOtro = sensores.indexOf(otro);
                    if (conexiones.get(idOtro) < 3 && !hayCiclo(idSensor, idOtro)) {
                        double distancia = calcularDistancia(sensor, otro);
    
                        if (distancia < menorDistancia) {
                            menorDistancia = distancia;
                            mejorDestino = idOtro;
                        }
                    }
                }
            }
            if (mejorDestino != -1) {
                grafo.set(idSensor, mejorDestino);
                conexiones.set(mejorDestino, conexiones.get(mejorDestino) + 1);
            }
        }
    }

    public boolean hayCiclo(int origen, int destino) {
        boolean[] visitado = new boolean[grafo.size()];
        return dfs(destino, origen, visitado);
    }
    
    private boolean dfs(int nodo, int objetivo, boolean[] visitado) {
        if (nodo == objetivo) return true; 
        if (visitado[nodo]) return false; 
        visitado[nodo] = true;
        
        int siguiente = grafo.get(nodo);  
        if (siguiente != -1) { 
            if (dfs(siguiente, objetivo, visitado)) {
                return true;
            }
        }
        return false;
    }

    public double calcularDistancia(Sensor sensor, Object destino) {
        int x1 = sensor.getCoordX();
        int y1 = sensor.getCoordY();
        int x2 = (destino instanceof Sensor) ? ((Sensor) destino).getCoordX() : ((Centro) destino).getCoordX();
        int y2 = (destino instanceof Sensor) ? ((Sensor) destino).getCoordY() : ((Centro) destino).getCoordY();
    
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2)); 
    }


    public boolean cambiarConexion(int idSensor, int idNuevoDestino)
    {
        //miro si hay ciclos
        if(hayCiclo(idSensor, idNuevoDestino)) return false;

        //miro el número máximo de conexiones
        if(idNuevoDestino < sensores.size()) {
            if(conexiones.get(idNuevoDestino) >= 3) return false;
        }
        else if(conexiones.get(idNuevoDestino) >= 25) return false;

        //se le resta 1 al antiguo destino
        int index = grafo.get(idSensor);
        conexiones.set(index, conexiones.get(index) - 1);    

        //se le suma 1 al nuevo destino
        conexiones.set(idNuevoDestino, conexiones.get(idNuevoDestino) + 1);

        //se cambia el destino
        grafo.set(idSensor, idNuevoDestino);

        return true;
    }

    // A -> B        A -> D
    //          => 
    // C -> D        C -> B
    public boolean intercambiarConexiones(int idA, int idC) 
    {
        if(idA == idC) return false;

        int idB = grafo.get(idA);
        int idD = grafo.get(idC);

        //mirar si se crean ciclos
        if(hayCiclo(idA, idD) || hayCiclo(idC, idB)) return false;

        //hacer el cambio
        grafo.set(idA, idD);
        grafo.set(idC, idB);

        return true;
    }

    
    public Double heuristicCostValue(boolean imprimirInfo) {
        // Reiniciar datos recibidos
        for(int i = 0; i < sensores.size() + centros.size(); i++) {
            datosRecibidos.set(i, 0.0);
        }
    
        ArrayList<ArrayList<Integer>> componentesConexos = new ArrayList<>();
        boolean[] visitado = new boolean[grafo.size()];
        Double costeTotal = 0.0;
    
        // Crear grafo invertido
        ArrayList<ArrayList<Integer>> grafoInvertido = new ArrayList<>();
        for (int i = 0; i < grafo.size(); i++) {
            grafoInvertido.add(new ArrayList<>());
        }
    
        // Llenar grafo invertido
        for (int i = 0; i < grafo.size(); i++) {
            int destino = grafo.get(i);
            if (destino != -1) {
                grafoInvertido.get(destino).add(i);
            }
        }
    
        // DFS para identificar componentes conexos
        for (int i = 0; i < grafo.size(); i++) {
            if (!visitado[i]) {
                ArrayList<Integer> componente = new ArrayList<>();
                dfsComponente(i, visitado, componente, grafo, grafoInvertido);
                componentesConexos.add(componente);
            }
        }
    
        // Solo imprimir si se solicita
        if (imprimirInfo) {
            int numCompVacias = 0;
            for (ArrayList<Integer> componente : componentesConexos) {
                if (componente.size() <= 1) numCompVacias++;
            }
            System.out.println("Componentes vacías (<=1 nodo): " + numCompVacias);
        }
    
        // Calcular coste para cada componente
        for (ArrayList<Integer> componente : componentesConexos) {
            ArrayList<Integer> ordenTopologicoComponente = ordenacionTopologica(componente);
            costeTotal += calcularCosteComponente(ordenTopologicoComponente);
        }
    
        return costeTotal;
    }
    
    private void dfsComponente(int nodo, boolean[] visitado, ArrayList<Integer> componente,
                                ArrayList<Integer> grafo, ArrayList<ArrayList<Integer>> grafoInvertido) {
        visitado[nodo] = true;   
        componente.add(nodo);     
    
        // Explorar las conexiones salientes
        int destino = grafo.get(nodo);
        if (destino != -1 && !visitado[destino]) {
            dfsComponente(destino, visitado, componente, grafo, grafoInvertido);
        }
    
        // Explorar las conexiones entrantes (considerando el grafo invertido)
        for (int origen : grafoInvertido.get(nodo)) {
            if (!visitado[origen]) {
                dfsComponente(origen, visitado, componente, grafo, grafoInvertido);
            }
        }
    }

    private ArrayList<Integer> ordenacionTopologica(ArrayList<Integer> componente) {
        int[] gradoEntrante = new int[grafo.size()];
        ArrayList<Integer> ordenTopologico = new ArrayList<>();

        for (int nodo : componente) {
            int vecino = grafo.get(nodo);
            if (vecino != -1) {
                gradoEntrante[vecino]++;
            }
        }

        Queue<Integer> cola = new LinkedList<>();
        for (int nodo : componente) {
            if (gradoEntrante[nodo] == 0) {
                cola.offer(nodo);
            }
        }

        // Realizar la ordenación topológica
        while (!cola.isEmpty()) {
            int nodo = cola.poll();
            ordenTopologico.add(nodo);

            int vecino = grafo.get(nodo);
            if (vecino != -1) {
                gradoEntrante[vecino]--;
                if (gradoEntrante[vecino] == 0) {
                    cola.offer(vecino);
                }
            }
        }

        return ordenTopologico;
    }

    private Double calcularCosteComponente(ArrayList<Integer> componente) {
        double costeTotal = 0;

        for (int nodo : componente) {
            if (!esSensor(nodo)) continue;
            
            Sensor origen = sensores.get(nodo);
            int idDestino = grafo.get(nodo);
            double datos = datosRecibidos.get(nodo);

            Object destino = obtenerDestino(idDestino);
            double distancia = calcularDistancia(origen, destino);

            double volumenTransmitido = calcularVolumenTransmitido(origen, datos);
            datosRecibidos.set(idDestino, datosRecibidos.get(idDestino) + volumenTransmitido);

            costeTotal += distancia * distancia * volumenTransmitido;
        }
        return costeTotal;
    }

    public double heuristicDataLoss() {
        double perdidaTotal = 0;

        for (int i = 0; i < datosRecibidos.size(); i++){
            double datos = datosRecibidos.get(i);
            if (datos <= 0) continue;
            
            if(esSensor(i)) {
                Sensor sensor = sensores.get(i);
                double capacidad = sensor.getCapacidad();
                if(datos > capacidad*2) perdidaTotal += (datos - capacidad*2);
            }
            else {
                if(datos > 150) perdidaTotal += (datos - 150);
            }
        }
        return perdidaTotal;
    }

    public double bytesTotales(){
        double pesoMax = 0;
        for(Sensor s : sensores) {
            pesoMax += s.getCapacidad();
        }
        return pesoMax;
    }

    public double heuristicValue() {
        double alpha = 1;  
        double beta = 2000;  
        return alpha * heuristicCostValue(false) + beta * heuristicDataLoss();
    }


}

