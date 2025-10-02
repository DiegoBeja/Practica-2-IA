import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        Busquedas x = new Busquedas();

        System.out.print("¿Cuál será el nodo raíz?");
        String nodoRaiz = scanner.nextLine();
        nodoRaiz = nodoRaiz.toUpperCase();
        char raiz = nodoRaiz.charAt(0);

        System.out.print("¿Cuál es el nodo objetivo?");
        String nodoObjetivo = scanner.nextLine();
        nodoObjetivo = nodoObjetivo.toUpperCase();
        char objetivo = nodoObjetivo.charAt(0);

        scanner.close();
        x.GBFS(raiz, objetivo);
        System.out.println(" ");
        x.UCS(raiz, objetivo);
    }
}
