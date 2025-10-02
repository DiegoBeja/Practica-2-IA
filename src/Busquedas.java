import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.SQLOutput;
import java.util.*;

public class Busquedas {
    public Busquedas(){

    }

    public void GBFS(char raiz, char objetivo) throws IOException {
        String ruta = "C:\\Users\\bombo\\OneDrive\\Desktop\\6to\\IA\\practica2\\src\\prueba.txt";

        Map<Character, List<Character>> grafo = leerGrafo(ruta);     // conexiones
        Map<Character, Integer> heuristicas = leerHeuristicas(ruta);

        List<Character> open = new ArrayList<>();
        List<Character> close = new ArrayList<>();

        open.add(raiz);
        while(!open.isEmpty()){
            System.out.println("~~~ GBFS ~~~");
            System.out.println("Open = " + open.toString());
            System.out.println("Close = " + close.toString());

            char actual = open.remove(0);
            close.add(actual);

            if(actual == objetivo){
                int costo = 0;
                for (char nodo : close) {
                    costo += heuristicas.getOrDefault(nodo, 0);
                }
                System.out.println("Nodo encontrado: " + actual);
                System.out.println("Costo final: " + costo);
                return;
            }

            List<Character> hijos = grafo.getOrDefault(actual, new ArrayList<>());
            char mejorHijo = 0;
            int mejorHeuristica = Integer.MAX_VALUE;

            for (char x : hijos) {
                if (!close.contains(x) && !open.contains(x)) {
                    int h = heuristicas.getOrDefault(x, Integer.MAX_VALUE);
                    if (h < mejorHeuristica) {
                        mejorHeuristica = h;
                        mejorHijo = x;
                    }
                }
            }
            if (mejorHijo != 0) {
                open.add(mejorHijo);
            }
        }
        System.out.println("No se encontro el nodo objetivo");
    }

    public void UCS(char raiz, char objetivo) throws IOException {
        String ruta = "C:\\Users\\bombo\\OneDrive\\Desktop\\6to\\IA\\practica2\\src\\prueba.txt";
        Map<Character, List<AbstractMap.SimpleEntry<Character, Integer>>> grafo = leerGrafoConCosto(ruta);
        PriorityQueue<AbstractMap.SimpleEntry<Character, Integer>> frontera =
                new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));

        Set<Character> visitados = new LinkedHashSet<>();
        Map<Character, Character> padres = new HashMap<>();
        Map<Character, Integer> mejorCosto = new HashMap<>();
        frontera.add(new AbstractMap.SimpleEntry<>(raiz, 0));
        padres.put(raiz, null);

        while (!frontera.isEmpty()) {
            AbstractMap.SimpleEntry<Character, Integer> actual = frontera.poll();
            char nodoActual = actual.getKey();
            int costoActual = actual.getValue();

            if (visitados.contains(nodoActual)) continue;
            visitados.add(nodoActual);

            System.out.println("~~~ UCS ~~~");
            System.out.println("Visitados = " + visitados.toString());
            System.out.println("Frontera = " + frontera.toString());

            if (nodoActual == objetivo) {
                List<Character> camino = new ArrayList<>();
                char nodo = objetivo;
                while (nodo != raiz) {
                    camino.add(nodo);
                    nodo = padres.get(nodo);
                }
                camino.add(raiz);
                Collections.reverse(camino);

                System.out.println("Se encontro el nodo objetivo: " + nodoActual);
                System.out.println("Camino optimo: " + camino.toString());
                System.out.println("Costo total: " + costoActual);
                return;
            }

            List<AbstractMap.SimpleEntry<Character, Integer>> hijos =
                    grafo.getOrDefault(nodoActual, new ArrayList<>());

            for (AbstractMap.SimpleEntry<Character, Integer> hijo : hijos) {
                char destino = hijo.getKey();
                int costoArista = hijo.getValue();
                int nuevoCosto = costoActual + costoArista;

                if (!visitados.contains(destino)) {
                    if (!mejorCosto.containsKey(destino) || nuevoCosto < mejorCosto.get(destino)) {
                        frontera.add(new AbstractMap.SimpleEntry<>(destino, nuevoCosto));
                        padres.put(destino, nodoActual);
                        mejorCosto.put(destino, nuevoCosto);
                    }
                }
            }
        }

        System.out.println("No se encontro el nodo objetivo");
    }


    public Map<Character, Integer> leerHeuristicas(String rutaArchivo) throws IOException {
        Map<Character, Integer> heuristicas = new HashMap<>();
        boolean seccionHeuristicas = false;

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;

            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.equals("X")) {
                    seccionHeuristicas = true;
                    continue;
                }
                if (!seccionHeuristicas || linea.isEmpty()) continue;

                String[] partes = linea.split(":");
                if (partes.length != 2) continue;

                char nodo = partes[0].trim().charAt(0);
                int heuristica = Integer.parseInt(partes[1].trim());

                heuristicas.put(nodo, heuristica);
            }
        }

        return heuristicas;
    }

    public Map<Character, List<Character>> leerGrafo(String rutaArchivo) throws IOException {
        Map<Character, List<Character>> grafo = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;

            while ((linea = br.readLine()) != null) {
                linea = linea.trim();

                if (linea.equals("X")) break;
                if (linea.isEmpty() || !linea.contains(":")) continue;

                String[] partes = linea.split(":");
                if (partes.length != 2) continue;

                String[] nodos = partes[0].split(",");
                if (nodos.length != 2) continue;

                char origen = nodos[0].trim().charAt(0);
                char destino = nodos[1].trim().charAt(0);

                grafo.putIfAbsent(origen, new ArrayList<>());
                grafo.get(origen).add(destino);
            }
        }

        return grafo;
    }


    public Map<Character, List<AbstractMap.SimpleEntry<Character, Integer>>> leerGrafoConCosto(String rutaArchivo) throws IOException {
        Map<Character, List<AbstractMap.SimpleEntry<Character, Integer>>> grafo = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;

            while ((linea = br.readLine()) != null) {
                linea = linea.trim();

                if (linea.equals("X")) break;
                if (linea.isEmpty() || !linea.contains(":")) continue;

                String[] partes = linea.split(":");
                if (partes.length != 2) continue;

                String[] nodos = partes[0].split(",");
                if (nodos.length != 2) continue;

                char origen = nodos[0].trim().charAt(0);
                char destino = nodos[1].trim().charAt(0);
                int costo = Integer.parseInt(partes[1].trim());

                grafo.putIfAbsent(origen, new ArrayList<>());
                grafo.get(origen).add(new AbstractMap.SimpleEntry<>(destino, costo));
            }
        }

        return grafo;
    }

}
